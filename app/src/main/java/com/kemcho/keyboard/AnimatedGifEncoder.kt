package com.kemcho.keyboard

import android.graphics.Bitmap
import java.io.OutputStream

/**
 * Lightweight, zero-dependency pure Kotlin GIF89a animated encoder.
 * Encodes multi-frame looping GIFs directly on device using a fast
 * 256-color palette (6x6x6 RGB cube + 40 neutral/accent ramp entries)
 * and a standard LZW compressor.
 */
class AnimatedGifEncoder(
    private val output: OutputStream,
    private val width: Int,
    private val height: Int,
    private val delayCs: Int = 12 // 120ms per frame
) {
    private val paletteR = IntArray(256)
    private val paletteG = IntArray(256)
    private val paletteB = IntArray(256)
    private val colorCache = HashMap<Int, Int>(4096)

    private var started = false
    private val bitBuf = ByteArray(256)
    private var bitBufLen = 0
    private var curAccum = 0
    private var curBits = 0

    init {
        buildPalette()
    }

    private fun buildPalette() {
        var idx = 0
        // 6x6x6 uniform RGB cube (216 colors)
        for (r in 0..5) {
            for (g in 0..5) {
                for (b in 0..5) {
                    paletteR[idx] = r * 51
                    paletteG[idx] = g * 51
                    paletteB[idx] = b * 51
                    idx++
                }
            }
        }
        // Remaining 40 entries: smooth grayscale ramp for crisp anti-aliased text
        for (i in 0 until 40) {
            val v = (i * 255) / 39
            paletteR[idx] = v
            paletteG[idx] = v
            paletteB[idx] = v
            idx++
        }
    }

    fun start() {
        if (started) return
        started = true

        // Header
        output.write("GIF89a".toByteArray(Charsets.US_ASCII))

        // Logical Screen Descriptor
        writeShort(width)
        writeShort(height)
        output.write(0xF7) // Global color table flag=1, color res=7, sort=0, size=7 (256 colors)
        output.write(0)    // Background color index
        output.write(0)    // Pixel aspect ratio

        // Global Color Table (768 bytes)
        for (i in 0 until 256) {
            output.write(paletteR[i])
            output.write(paletteG[i])
            output.write(paletteB[i])
        }

        // NETSCAPE2.0 looping application extension (loop forever)
        output.write(0x21)
        output.write(0xFF)
        output.write(0x0B)
        output.write("NETSCAPE2.0".toByteArray(Charsets.US_ASCII))
        output.write(0x03)
        output.write(0x01)
        writeShort(0) // 0 = infinite loop
        output.write(0x00)
    }

    fun addFrame(bitmap: Bitmap) {
        if (!started) start()
        val scaled = if (bitmap.width == width && bitmap.height == height) {
            bitmap
        } else {
            Bitmap.createScaledBitmap(bitmap, width, height, true)
        }

        val totalPixels = width * height
        val argb = IntArray(totalPixels)
        scaled.getPixels(argb, 0, width, 0, 0, width, height)

        val indexed = ByteArray(totalPixels)
        for (i in 0 until totalPixels) {
            indexed[i] = quantize(argb[i]).toByte()
        }

        // Graphic Control Extension
        output.write(0x21)
        output.write(0xF9)
        output.write(0x04)
        output.write(0x04) // disposal = do not dispose
        writeShort(delayCs)
        output.write(0x00) // no transparency
        output.write(0x00)

        // Image Descriptor
        output.write(0x2C)
        writeShort(0)
        writeShort(0)
        writeShort(width)
        writeShort(height)
        output.write(0x00) // no local color table, non-interlaced

        // LZW Image Data
        encodeLzw(indexed)
    }

    fun finish() {
        if (!started) start()
        output.write(0x3B) // GIF Trailer
        output.flush()
    }

    private fun quantize(color: Int): Int {
        val rgb = color and 0x00FFFFFF
        val cached = colorCache[rgb]
        if (cached != null) return cached

        val r = (rgb shr 16) and 0xFF
        val g = (rgb shr 8) and 0xFF
        val b = rgb and 0xFF

        // Fast cube candidate + grayscale candidate check
        val cr = (r + 25) / 51
        val cg = (g + 25) / 51
        val cb = (b + 25) / 51
        var bestIdx = cr * 36 + cg * 6 + cb
        var bestDist = colorDistSq(r, g, b, paletteR[bestIdx], paletteG[bestIdx], paletteB[bestIdx])

        val grayIdx = 216 + (((r + g + b) / 3) * 39 + 127) / 255
        val grayDist = colorDistSq(r, g, b, paletteR[grayIdx], paletteG[grayIdx], paletteB[grayIdx])
        if (grayDist < bestDist) {
            bestIdx = grayIdx
        }

        if (colorCache.size < 8192) {
            colorCache[rgb] = bestIdx
        }
        return bestIdx
    }

    private fun colorDistSq(r1: Int, g1: Int, b1: Int, r2: Int, g2: Int, b2: Int): Int {
        val dr = r1 - r2
        val dg = g1 - g2
        val db = b1 - b2
        return dr * dr + dg * dg + db * db
    }

    private fun encodeLzw(pixels: ByteArray) {
        val initCodeSize = 8
        val clearCode = 1 shl initCodeSize // 256
        val eofCode = clearCode + 1        // 257

        output.write(initCodeSize)
        bitBufLen = 0
        curAccum = 0
        curBits = 0

        val hashSize = 5003
        val htab = IntArray(hashSize) { -1 }
        val codetab = IntArray(hashSize)

        var codeSize = initCodeSize + 1 // 9
        var maxCode = (1 shl codeSize) - 1 // 511
        var freeEnt = eofCode + 1 // 258

        fun resetTable() {
            for (i in 0 until hashSize) htab[i] = -1
            codeSize = initCodeSize + 1
            maxCode = (1 shl codeSize) - 1
            freeEnt = eofCode + 1
        }

        emitCode(clearCode, codeSize)
        if (pixels.isEmpty()) {
            emitCode(eofCode, codeSize)
            flushBits()
            output.write(0x00)
            return
        }

        var ent = pixels[0].toInt() and 0xFF
        val hshift = 4

        for (pIdx in 1 until pixels.size) {
            val c = pixels[pIdx].toInt() and 0xFF
            val fcode = (c shl 12) + ent
            var i = ((c shl hshift) xor ent) % hashSize
            if (i < 0) i += hashSize

            if (htab[i] == fcode) {
                ent = codetab[i]
                continue
            }

            if (htab[i] >= 0) {
                var disp = hashSize - i
                if (i == 0) disp = 1
                var found = false
                while (true) {
                    i -= disp
                    if (i < 0) i += hashSize
                    if (htab[i] == fcode) {
                        ent = codetab[i]
                        found = true
                        break
                    }
                    if (htab[i] < 0) break
                }
                if (found) continue
            }

            emitCode(ent, codeSize)
            ent = c

            if (freeEnt < 4096) {
                codetab[i] = freeEnt
                htab[i] = fcode
                freeEnt++
                if (freeEnt > maxCode && codeSize < 12) {
                    codeSize++
                    maxCode = (1 shl codeSize) - 1
                }
            } else {
                emitCode(clearCode, codeSize)
                resetTable()
            }
        }

        emitCode(ent, codeSize)
        emitCode(eofCode, codeSize)
        flushBits()
        output.write(0x00) // block terminator
    }

    private fun emitCode(code: Int, bits: Int) {
        curAccum = curAccum or (code shl curBits)
        curBits += bits
        while (curBits >= 8) {
            bitBuf[bitBufLen++] = (curAccum and 0xFF).toByte()
            curAccum = curAccum ushr 8
            curBits -= 8
            if (bitBufLen >= 254) {
                flushBlock()
            }
        }
    }

    private fun flushBits() {
        while (curBits > 0) {
            bitBuf[bitBufLen++] = (curAccum and 0xFF).toByte()
            curAccum = curAccum ushr 8
            curBits -= 8
            if (bitBufLen >= 254) {
                flushBlock()
            }
        }
        flushBlock()
    }

    private fun flushBlock() {
        if (bitBufLen > 0) {
            output.write(bitBufLen)
            output.write(bitBuf, 0, bitBufLen)
            bitBufLen = 0
        }
    }

    private fun writeShort(value: Int) {
        output.write(value and 0xFF)
        output.write((value shr 8) and 0xFF)
    }
}
