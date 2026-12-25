export interface ChunkSendOptions {
  chunkSizeKb: number;
  maxBufferedBytes?: number;
  onProgress?: (sentBytes: number, totalBytes: number) => void;
}

export async function sendBlobInChunks(
  channel: RTCDataChannel,
  blob: Blob,
  opts: ChunkSendOptions
): Promise<void> {
  const chunkSize = Math.max(16, Math.min(64, opts.chunkSizeKb)) * 1024;
  const maxBuffered = opts.maxBufferedBytes ?? 512 * 1024;
  let offset = 0;

  while (offset < blob.size) {
    while (channel.bufferedAmount > maxBuffered) {
      await new Promise((r) => setTimeout(r, 25));
    }
    const slice = blob.slice(offset, offset + chunkSize);
    const buffer = await slice.arrayBuffer();
    channel.send(buffer);
    offset += buffer.byteLength;
    opts.onProgress?.(offset, blob.size);
  }
}

export function shouldFallbackToCloudRelay(
  lanConnected: boolean,
  onWifi: boolean,
  wifiOnlyMediaUpload: boolean
): "webrtc-lan" | "cloud-ttl" | "wait-for-wifi" {
  if (lanConnected) return "webrtc-lan";
  if (wifiOnlyMediaUpload && !onWifi) return "wait-for-wifi";
  return "cloud-ttl";
}
