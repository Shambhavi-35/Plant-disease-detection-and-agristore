import * as tf from "@tensorflow/tfjs-node";
import fs from "fs";
import path from "path";
import { createCanvas, loadImage } from "canvas";
import { fileURLToPath } from "url";

// ---------------- PATH FIX ----------------
const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

// ---------------- CONFIG ----------------
const IMAGE_SIZE = 224;
const BATCH_SIZE = 16;
const EPOCHS = 20;

const DATA_DIR = path.join(__dirname, "uploads");
const MODEL_DIR = path.join(__dirname, "model");

// ---------------- READ CLASSES ----------------
const labels = fs.readdirSync(DATA_DIR).filter(folder =>
  fs.statSync(path.join(DATA_DIR, folder)).isDirectory()
);

console.log("✅ Classes:", labels);

// ---------------- SAVE CLASS INDICES ----------------
if (!fs.existsSync(MODEL_DIR)) fs.mkdirSync(MODEL_DIR);

const classIndices = {};
labels.forEach((label, index) => classIndices[index] = label);

fs.writeFileSync(
  path.join(MODEL_DIR, "class_indices.json"),
  JSON.stringify(classIndices, null, 2)
);

// ---------------- IMAGE → TENSOR ----------------
async function imageToTensor(filePath) {
  const img = await loadImage(filePath);
  const canvas = createCanvas(IMAGE_SIZE, IMAGE_SIZE);
  const ctx = canvas.getContext("2d");
  ctx.drawImage(img, 0, 0, IMAGE_SIZE, IMAGE_SIZE);

  return tf.browser.fromPixels(canvas).toFloat().div(255);
}

// ---------------- ASYNC DATA GENERATOR ----------------
async function* dataGenerator() {
  for (let i = 0; i < labels.length; i++) {
    const classDir = path.join(DATA_DIR, labels[i]);
    const files = fs.readdirSync(classDir);

    for (const file of files) {
      const imagePath = path.join(classDir, file);
      const xs = await imageToTensor(imagePath);
      const ys = tf.oneHot(i, labels.length);
      yield { xs, ys };
    }
  }
}

// ---------------- DATASET ----------------
const dataset = tf.data
  .generator(dataGenerator)
  .shuffle(500)
  .batch(BATCH_SIZE)
  .prefetch(1);

// ---------------- MODEL ----------------
console.log("⬇ Loading MobileNet...");
const mobilenet = await tf.loadLayersModel(
  "https://storage.googleapis.com/tfjs-models/tfjs/mobilenet_v2_1.0_224/model.json"
);

mobilenet.trainable = false;

const featureExtractor = tf.model({
  inputs: mobilenet.inputs,
  outputs: mobilenet.getLayer("global_average_pooling2d").output,
});

const model = tf.sequential();
model.add(featureExtractor);
model.add(tf.layers.dense({ units: 256, activation: "relu" }));
model.add(tf.layers.dropout({ rate: 0.4 }));
model.add(tf.layers.dense({ units: labels.length, activation: "softmax" }));

model.compile({
  optimizer: tf.train.adam(0.0001),
  loss: "categoricalCrossentropy",
  metrics: ["accuracy"]
});

// ---------------- TRAIN ----------------
console.log("🚀 Training started...");
await model.fitDataset(dataset, { epochs: EPOCHS });

console.log("🎉 Training completed");

// ---------------- SAVE ----------------
await model.save(`file://${MODEL_DIR}`);
console.log("✔ Model saved");

process.exit(0);
