// Wire types mirroring the server's CustomWSMessage sealed class
// (see src/main/kotlin/.../api/CustomWSMessage.kt).
// The discriminator field is `type` (kotlinx-serialization default for
// @SerialName on a sealed class).

export type PaymentRequest = {
  type: "PaymentRequest";
  amount: number;
  merchantId: string;
};

export type PaymentUrlGenerated = {
  type: "PaymentUrlGenerated";
  paymentUrl: string;
};

export type PaymentCompleted = {
  type: "PaymentCompleted";
  reference: string;
  merchantId: string;
};

export type ServerMessage = PaymentUrlGenerated | PaymentCompleted;
export type ClientMessage = PaymentRequest;

export type SessionStatus = "pending" | "paid" | "lost";

export type Session = {
  reference: string;
  amount: number;
  merchantId: string;
  status: SessionStatus;
  paymentUrl?: string;
};

// The server's SolanaService emits URLs of the form
//   solana:<PUBKEY>?amount=<amount>&reference=<reference>
// We extract the reference back out of the URL so the client can key
// incoming PaymentCompleted messages against the right card.
export function parseReferenceFromUrl(url: string): string | null {
  try {
    const reference = new URL(url).searchParams.get("reference");
    return reference;
  } catch {
    return null;
  }
}
