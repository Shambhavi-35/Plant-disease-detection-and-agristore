import express from "express";
import multer from "multer";
import cors from "cors";
import helmet from "helmet";
import morgan from "morgan";
import fs from "fs";
import path from "path";
import { fileURLToPath } from "url";
import * as tf from "@tensorflow/tfjs";
import sharp from "sharp";

// ---------------- PATH SETUP ----------------
const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const MODEL_DIR = path.join(__dirname, "model");
const UPLOAD_DIR = path.join(__dirname, "temp_uploads");

// ---------------- APP ----------------
const app = express();
app.use(cors());
app.use(helmet());
app.use(morgan("dev"));
app.use(express.json());

// ---------------- UPLOAD ----------------
if (!fs.existsSync(UPLOAD_DIR)) fs.mkdirSync(UPLOAD_DIR);

const upload = multer({ dest: UPLOAD_DIR });

// ---------------- GLOBAL ----------------
let model;
let labels = [];
let diseaseInfo = {};
const CONFIDENCE_THRESHOLD = 0.70;

// ---------------- LOAD MODEL (NO FETCH) ----------------
async function initialize() {
  try {
    // Load class indices
    const classIndices = JSON.parse(
      fs.readFileSync(path.join(__dirname, "class_indices.json"), "utf8")
    );

    labels = Object.keys(classIndices)
      .map(Number)
      .sort((a, b) => a - b)
      .map(i => classIndices[i]);

    // Load disease info
    diseaseInfo = JSON.parse(
      fs.readFileSync(path.join(__dirname, "diseaseInfo.json"), "utf8")
    );

    // Load model.json
    const modelJsonPath = path.join(MODEL_DIR, "model.json");
    const modelJSON = JSON.parse(fs.readFileSync(modelJsonPath, "utf8"));

    // Load weights manually
    const weightManifest = modelJSON.weightsManifest[0];
    const weightData = [];

    for (const p of weightManifest.paths) {
      const buffer = fs.readFileSync(path.join(MODEL_DIR, p));
      weightData.push(buffer.buffer);
    }

    model = await tf.loadLayersModel(
      tf.io.fromMemory(modelJSON, weightData)
    );

    console.log("✅ Model & metadata loaded successfully");

  } catch (err) {
    console.error("❌ Model initialization failed:", err.message);
  }
}

// ---------------- HEALTH CHECK ----------------
app.get("/", (req, res) => {
  res.send("🌱 Plant Disease Detection API Running");
});

// ---------------- PREDICT ----------------
app.post("/predict", upload.single("image"), async (req, res) => {
  if (!req.file) {
    return res.status(400).json({
      status: "error",
      message: "No image uploaded"
    });
  }

  try {
    // Preprocess image
    const imageBuffer = await sharp(req.file.path)
      .resize(224, 224)
      .removeAlpha()
      .raw()
      .toBuffer();

    const inputTensor = tf.tensor3d(imageBuffer, [224, 224, 3])
      .toFloat()
      .div(255.0)
      .expandDims(0);

    // Predict
    const prediction = model.predict(inputTensor);
    const scores = Array.from(await prediction.data());

    const maxIndex = scores.indexOf(Math.max(...scores));
    const confidence = scores[maxIndex];

    // Confidence filter
    if (confidence < CONFIDENCE_THRESHOLD) {
      return res.json({
        status: "unknown",
        message: "Disease not confidently detected",
        confidence: (confidence * 100).toFixed(2)
      });
    }

    const label = labels[maxIndex];
    const info = diseaseInfo[label] || {
      solution: "Maintain crop hygiene",
      pesticide: "Consult agriculture expert"
    };

    res.json({
      status: "success",
      disease: label,
      confidence: (confidence * 100).toFixed(2),
      solution: info.solution,
      pesticide: info.pesticide
    });

  } catch (err) {
    res.status(500).json({
      status: "error",
      message: err.message
    });
  } finally {
    fs.unlinkSync(req.file.path);
  }
});

// ---------------- START SERVER ----------------
const PORT = 5000;
app.listen(PORT, async () => {
  console.log(`🚀 Server running on port ${PORT}`);
  await initialize();
});
