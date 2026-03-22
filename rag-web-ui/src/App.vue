<script setup lang="ts">
import { ref } from "vue";
import { message } from "ant-design-vue";
import { chat, ingestDocument } from "./api/client";

const activeKey = ref("chat");

const conversationId = ref(`conv-${Date.now()}`);
const userMessage = ref("");
const answer = ref("");
const chatLoading = ref(false);

async function onSend() {
  if (!conversationId.value.trim() || !userMessage.value.trim()) {
    message.warning("请填写会话 ID 与消息内容");
    return;
  }
  chatLoading.value = true;
  answer.value = "";
  try {
    answer.value = await chat({
      conversationId: conversationId.value.trim(),
      message: userMessage.value.trim(),
    });
    message.success("已生成回答");
  } catch (e) {
    message.error(e instanceof Error ? e.message : "对话失败");
  } finally {
    chatLoading.value = false;
  }
}

const absolutePath = ref("");
const ingestLoading = ref(false);
const ingestResult = ref<{ recordId: number; chunkCount: number } | null>(null);

async function onIngest() {
  if (!absolutePath.value.trim()) {
    message.warning("请填写服务器可访问的绝对路径");
    return;
  }
  ingestLoading.value = true;
  ingestResult.value = null;
  try {
    ingestResult.value = await ingestDocument({
      absolutePath: absolutePath.value.trim(),
    });
    message.success("入库完成");
  } catch (e) {
    message.error(e instanceof Error ? e.message : "入库失败");
  } finally {
    ingestLoading.value = false;
  }
}
</script>

<template>
  <a-layout class="layout">
    <a-layout-header class="header">
      <div class="brand">企业私有 RAG</div>
      <div class="sub">调用后端 API：对话检索与文档入库</div>
    </a-layout-header>
    <a-layout-content class="content">
      <a-card title="控制台" :bordered="false">
        <a-tabs v-model:activeKey="activeKey">
          <a-tab-pane key="chat" tab="对话（RAG）">
            <a-space direction="vertical" style="width: 100%" size="middle">
              <a-form layout="vertical">
                <a-form-item label="会话 ID（同一 ID 共享对话记忆）">
                  <a-input v-model:value="conversationId" placeholder="例如 default 或业务会话号" />
                </a-form-item>
                <a-form-item label="用户消息">
                  <a-textarea
                    v-model:value="userMessage"
                    :rows="5"
                    placeholder="输入你的问题…"
                  />
                </a-form-item>
                <a-form-item>
                  <a-button type="primary" :loading="chatLoading" @click="onSend">
                    发送
                  </a-button>
                </a-form-item>
              </a-form>
              <a-card v-if="answer" size="small" title="模型回答">
                <pre class="answer-block">{{ answer }}</pre>
              </a-card>
            </a-space>
          </a-tab-pane>
          <a-tab-pane key="ingest" tab="文档入库">
            <a-alert
              type="info"
              show-icon
              message="路径说明"
              description="此处为后端进程可见的绝对路径。若后端运行在 Docker 内，请填写容器内已挂载目录下的路径（见部署文档）。"
              style="margin-bottom: 16px"
            />
            <a-form layout="vertical">
              <a-form-item label="文件或目录绝对路径">
                <a-input
                  v-model:value="absolutePath"
                  placeholder="/path/to/file-or-dir"
                />
              </a-form-item>
              <a-form-item>
                <a-button type="primary" :loading="ingestLoading" @click="onIngest">
                  开始入库
                </a-button>
              </a-form-item>
            </a-form>
            <a-descriptions v-if="ingestResult" bordered size="small" title="入库结果">
              <a-descriptions-item label="记录 ID">
                {{ ingestResult.recordId }}
              </a-descriptions-item>
              <a-descriptions-item label="切片数量">
                {{ ingestResult.chunkCount }}
              </a-descriptions-item>
            </a-descriptions>
          </a-tab-pane>
        </a-tabs>
      </a-card>
    </a-layout-content>
    <a-layout-footer class="footer">enterprise-private-rag · 仅内网使用</a-layout-footer>
  </a-layout>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f5f5f5;
}
.header {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 16px 24px;
  height: auto;
  background: #001529;
  color: #fff;
}
.brand {
  font-size: 18px;
  font-weight: 600;
}
.sub {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 4px;
}
.content {
  padding: 24px;
  max-width: 960px;
  margin: 0 auto;
  width: 100%;
}
.footer {
  text-align: center;
  color: #888;
  background: transparent;
}
.answer-block {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 13px;
}
</style>
