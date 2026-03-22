package com.enterprise.rag.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rag")
public class RagProperties {

    private final Ollama ollama = new Ollama();
    private final Milvus milvus = new Milvus();
    private final Chunking chunking = new Chunking();
    private final ChatMemorySettings chatMemory = new ChatMemorySettings();

    public Ollama getOllama() {
        return ollama;
    }

    public Milvus getMilvus() {
        return milvus;
    }

    public Chunking getChunking() {
        return chunking;
    }

    public ChatMemorySettings getChatMemory() {
        return chatMemory;
    }

    public static class Ollama {
        private String baseUrl = "http://127.0.0.1:11434";
        private String chatModel = "llama3.1:70b";
        private String chatModelFallback = "llama3.1:8b";
        private int requestTimeoutSeconds = 600;
        private String embeddingModel = "bge-m3";
        private int embeddingRequestTimeoutSeconds = 120;
        private int maxConcurrentRequests = 32;
        private final RateLimit rateLimit = new RateLimit();

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getChatModel() {
            return chatModel;
        }

        public void setChatModel(String chatModel) {
            this.chatModel = chatModel;
        }

        public String getChatModelFallback() {
            return chatModelFallback;
        }

        public void setChatModelFallback(String chatModelFallback) {
            this.chatModelFallback = chatModelFallback;
        }

        public int getRequestTimeoutSeconds() {
            return requestTimeoutSeconds;
        }

        public void setRequestTimeoutSeconds(int requestTimeoutSeconds) {
            this.requestTimeoutSeconds = requestTimeoutSeconds;
        }

        public String getEmbeddingModel() {
            return embeddingModel;
        }

        public void setEmbeddingModel(String embeddingModel) {
            this.embeddingModel = embeddingModel;
        }

        public int getEmbeddingRequestTimeoutSeconds() {
            return embeddingRequestTimeoutSeconds;
        }

        public void setEmbeddingRequestTimeoutSeconds(int embeddingRequestTimeoutSeconds) {
            this.embeddingRequestTimeoutSeconds = embeddingRequestTimeoutSeconds;
        }

        public int getMaxConcurrentRequests() {
            return maxConcurrentRequests;
        }

        public void setMaxConcurrentRequests(int maxConcurrentRequests) {
            this.maxConcurrentRequests = maxConcurrentRequests;
        }

        public RateLimit getRateLimit() {
            return rateLimit;
        }

        public static class RateLimit {
            private boolean enabled = true;
            private int limitForPeriod = 20;
            private long periodMillis = 1000;

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

            public int getLimitForPeriod() {
                return limitForPeriod;
            }

            public void setLimitForPeriod(int limitForPeriod) {
                this.limitForPeriod = limitForPeriod;
            }

            public long getPeriodMillis() {
                return periodMillis;
            }

            public void setPeriodMillis(long periodMillis) {
                this.periodMillis = periodMillis;
            }
        }
    }

    public static class Milvus {
        private boolean enabled = true;
        private String host = "127.0.0.1";
        private int port = 19530;
        private String username = "";
        private String password = "";
        private String collectionName = "rag_chunks";
        private int dimension = 1024;
        private String indexType = "FLAT";
        private String metricType = "COSINE";
        private boolean autoFlushOnInsert = true;
        private int startupWaitSeconds = 120;
        private long startupRetryIntervalMillis = 500;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getCollectionName() {
            return collectionName;
        }

        public void setCollectionName(String collectionName) {
            this.collectionName = collectionName;
        }

        public int getDimension() {
            return dimension;
        }

        public void setDimension(int dimension) {
            this.dimension = dimension;
        }

        public String getIndexType() {
            return indexType;
        }

        public void setIndexType(String indexType) {
            this.indexType = indexType;
        }

        public String getMetricType() {
            return metricType;
        }

        public void setMetricType(String metricType) {
            this.metricType = metricType;
        }

        public boolean isAutoFlushOnInsert() {
            return autoFlushOnInsert;
        }

        public void setAutoFlushOnInsert(boolean autoFlushOnInsert) {
            this.autoFlushOnInsert = autoFlushOnInsert;
        }

        public int getStartupWaitSeconds() {
            return startupWaitSeconds;
        }

        public void setStartupWaitSeconds(int startupWaitSeconds) {
            this.startupWaitSeconds = startupWaitSeconds;
        }

        public long getStartupRetryIntervalMillis() {
            return startupRetryIntervalMillis;
        }

        public void setStartupRetryIntervalMillis(long startupRetryIntervalMillis) {
            this.startupRetryIntervalMillis = startupRetryIntervalMillis;
        }
    }

    public static class Chunking {
        private int maxSegmentChars = 1200;
        private int maxOverlapChars = 200;
        private int embeddingBatchSize = 64;

        public int getMaxSegmentChars() {
            return maxSegmentChars;
        }

        public void setMaxSegmentChars(int maxSegmentChars) {
            this.maxSegmentChars = maxSegmentChars;
        }

        public int getMaxOverlapChars() {
            return maxOverlapChars;
        }

        public void setMaxOverlapChars(int maxOverlapChars) {
            this.maxOverlapChars = maxOverlapChars;
        }

        public int getEmbeddingBatchSize() {
            return embeddingBatchSize;
        }

        public void setEmbeddingBatchSize(int embeddingBatchSize) {
            this.embeddingBatchSize = embeddingBatchSize;
        }
    }

    public static class ChatMemorySettings {
        private int maxMessages = 30;

        public int getMaxMessages() {
            return maxMessages;
        }

        public void setMaxMessages(int maxMessages) {
            this.maxMessages = maxMessages;
        }
    }
}
