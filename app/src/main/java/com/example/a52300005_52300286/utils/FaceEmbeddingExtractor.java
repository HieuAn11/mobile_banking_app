package com.example.a52300005_52300286.utils;

import android.content.Context;
import android.graphics.Bitmap;

import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.common.FileUtil;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class FaceEmbeddingExtractor {

    private Interpreter interpreter;

    public FaceEmbeddingExtractor(Context context) throws IOException {
        interpreter = new Interpreter(
                FileUtil.loadMappedFile(context, "MobileFaceNet.tflite")
        );
    }

    public float[] extract(Bitmap face) {
        ByteBuffer input = preprocess(face);
        float[][] output = new float[1][192];
        interpreter.run(input, output);
        return output[0];
    }

    private ByteBuffer preprocess(Bitmap bitmap) {
        Bitmap resized = Bitmap.createScaledBitmap(bitmap, 112, 112, true);
        ByteBuffer buffer =
                ByteBuffer.allocateDirect(1 * 112 * 112 * 3 * 4);
        buffer.order(ByteOrder.nativeOrder());

        for (int y = 0; y < 112; y++) {
            for (int x = 0; x < 112; x++) {
                int px = resized.getPixel(x, y);
                buffer.putFloat(((px >> 16 & 0xFF) - 127.5f) / 128f);
                buffer.putFloat(((px >> 8 & 0xFF) - 127.5f) / 128f);
                buffer.putFloat(((px & 0xFF) - 127.5f) / 128f);
            }
        }
        return buffer;
    }
}
