package com.example.milkpredictor;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OnnxValue;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import android.content.Context;
import java.io.InputStream;
import java.util.Collections;
import java.nio.FloatBuffer;

public class MilkPrediction {
    private final OrtEnvironment env;
    private final OrtSession session;

    public MilkPrediction(Context context) throws Exception {
        env = OrtEnvironment.getEnvironment();

        // Model dosyasını assets'ten oku
        InputStream modelStream = context.getAssets().open("sut_model.onnx");
        byte[] modelBytes = new byte[modelStream.available()];
        modelStream.read(modelBytes);
        modelStream.close();

        // Oturumu oluştur
        session = env.createSession(modelBytes, new OrtSession.SessionOptions());
    }

    public float predict(float[] inputFeatures) throws Exception {
        // Girdi tensörünü oluştur (1x8 boyutunda)
        long[] inputShape = {1, 8};
        FloatBuffer buffer = FloatBuffer.wrap(inputFeatures);
        OnnxTensor inputTensor = OnnxTensor.createTensor(env, buffer, inputShape);

        // Tahmini yap (Modelin girdi adını al)
        String inputName = session.getInputNames().iterator().next();
        try (OrtSession.Result results = session.run(Collections.singletonMap(inputName, inputTensor))) {

            // Çıktıyı al
            OnnxValue outputValue = results.get(0);
            float[][] outputArray = (float[][]) outputValue.getValue();
            return outputArray[0][0];
        }
    }

    public void close() throws Exception {
        if (session != null) {
            session.close();
        }
    }
}