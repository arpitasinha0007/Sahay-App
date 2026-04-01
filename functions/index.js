import express from "express";
import nodemailer from "nodemailer";
import cors from "cors";

const app = express();
app.use(cors());
app.use(express.json());

const transporter = nodemailer.createTransport({
  service: "gmail",
  auth: {
    user: process.env.EMAIL_USER,
    pass: process.env.EMAIL_PASS,
  },
});

app.post("/send-report", async (req, res) => {
  const { email, name, score, summary } = req.body;

  try {
    await transporter.sendMail({
      from: `"Calm App" <${process.env.EMAIL_USER}>`,
      to: email,
      subject: "Your Quiz Report 🌿",
      text: `Hi ${name},\n\nScore: ${score}\n\n${summary}`,
    });

    res.json({ success: true });
  } catch (err) {
    console.error(err);
    res.status(500).json({ success: false });
  }
});

app.listen(process.env.PORT || 3000);
