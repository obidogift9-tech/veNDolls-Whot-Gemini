// Hosting-side reference server for veNDolls Whot hidden payment endpoints.
// Deploy on your Node.js host; NEVER embed OPay Business keys or certificates in the Android APK.
import crypto from "node:crypto";
import express from "express";

const app = express();
app.use(express.json());

const txStore = new Map();

function signWithMerchantCertificate(payloadString) {
  const privateKey = process.env.OPAY_PRIVATE_KEY_PEM;
  if (!privateKey || privateKey.includes("YOUR_OPAY_PRIVATE_KEY_CERT_HERE")) {
    throw new Error("OPAY_PRIVATE_KEY_PEM must be set on the server.");
  }
  const signer = crypto.createSign("RSA-SHA256");
  signer.update(payloadString);
  signer.end();
  return signer.sign(privateKey, "base64");
}

app.post("/api/payments/create", async (req, res) => {
  const { amount, method, playerId } = req.body;
  const reference = `VND_${Date.now()}_${crypto.randomUUID().slice(0, 8)}`;
  txStore.set(reference, { reference, amount, method, playerId, verified: false, status: "pending" });

  const packageMap = {
    opay_business: "team.opay.pay",
    palmpay: "com.transsnet.palmpay",
    moniepoint: "com.moniepoint.personal",
  };

  // Call OPay Business Cashier/Order Create API on your server using process.env.OPAY_MERCHANT_ID,
  // process.env.OPAY_PUBLIC_KEY, and signWithMerchantCertificate(...), then return any native appIntentUri.
  res.json({
    reference,
    appIntentUri: null,
    targetPackage: packageMap[method] || null,
    status: "pending",
    message: `Order ${reference} created. Confirm ₦${amount} in ${method}.`,
  });
});

app.get("/api/payments/verify/:reference", async (req, res) => {
  const record = txStore.get(req.params.reference);
  if (!record) {
    return res.status(404).json({ reference: req.params.reference, verified: false, amountCredited: 0, status: "not_found" });
  }
  // In production, query OPay Business Order Status API and verify server webhook settlement before setting verified: true.
  res.json({
    reference: record.reference,
    verified: record.verified,
    amountCredited: record.verified ? record.amount : 0,
    status: record.status,
  });
});

app.post("/api/payments/webhook/opay", (req, res) => {
  // Verify OPay Business signature header/payload with your certificate before marking verified = true.
  const { reference, status } = req.body?.payload || req.body || {};
  if (reference && status === "SUCCESS" && txStore.has(reference)) {
    const rec = txStore.get(reference);
    rec.verified = true;
    rec.status = "success";
  }
  res.sendStatus(200);
});

app.post("/api/payouts/withdraw", async (req, res) => {
  const { amount, bankName, accountNumber, accountName, playerId } = req.body;
  // Call OPay Business Transfer-to-Bank API on your server using server-side merchant keys & certificate.
  res.json({
    reference: `WD_${Date.now()}`,
    accepted: false,
    debitedAmount: 0,
    status: "configure_opay_transfer_api",
    message: `Connect OPay Business payout API on server for ₦${amount} to ${bankName} (${accountNumber} - ${accountName}).`,
  });
});

app.listen(process.env.PORT || 8080);
