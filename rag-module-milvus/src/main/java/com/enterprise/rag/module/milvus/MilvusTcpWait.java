package com.enterprise.rag.module.milvus;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * 在创建 {@link dev.langchain4j.store.embedding.milvus.MilvusEmbeddingStore} 前等待 gRPC 端口可连，
 * 避免 Docker 启动较慢时应用先失败退出。
 */
public final class MilvusTcpWait {

    private MilvusTcpWait() {
    }

    public static void waitUntilReady(String host, int port, int waitSeconds, long retryIntervalMillis) {
        long deadline = System.currentTimeMillis() + waitSeconds * 1000L;
        int attempt = 0;
        while (System.currentTimeMillis() < deadline) {
            try (Socket socket = new Socket()) {
                int timeout = (int) Math.min(Math.max(retryIntervalMillis, 100), 5000);
                socket.connect(new InetSocketAddress(host, port), timeout);
                return;
            } catch (IOException e) {
                attempt++;
                try {
                    Thread.sleep(retryIntervalMillis);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while waiting for Milvus TCP " + host + ":" + port, ie);
                }
            }
        }
        throw new IllegalStateException(
                "Milvus not reachable at " + host + ":" + port + " within " + waitSeconds + "s (attempts=" + attempt + ")");
    }
}
