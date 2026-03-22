<script setup lang="ts">
import { onMounted, onUnmounted, ref } from "vue";
import { message } from "ant-design-vue";
import {
  chat,
  getStoredToken,
  ingestDocument,
  login,
  logout,
  register,
} from "./api/client";

const authed = ref(!!getStoredToken());
const authTab = ref<"login" | "register">("login");
const loginUser = ref("");
const loginPass = ref("");
const regUser = ref("");
const regPass = ref("");
const authLoading = ref(false);

function syncAuth() {
  authed.value = !!getStoredToken();
}

function onAuthExpired() {
  authed.value = false;
  message.warning("登录已失效，请重新登录");
}

onMounted(() => {
  window.addEventListener("rag-auth-expired", onAuthExpired);
});
onUnmounted(() => {
  window.removeEventListener("rag-auth-expired", onAuthExpired);
});

async function onLogin() {
  if (!loginUser.value.trim() || !loginPass.value) {
    message.warning("请输入用户名和密码");
    return;
  }
  authLoading.value = true;
  try {
    await login(loginUser.value.trim(), loginPass.value);
    syncAuth();
    message.success("登录成功");
    loginPass.value = "";
  } catch (e) {
    message.error(e instanceof Error ? e.message : "登录失败");
  } finally {
    authLoading.value = false;
  }
}

async function onRegister() {
  if (!regUser.value.trim() || !regPass.value) {
    message.warning("请输入用户名和密码");
    return;
  }
  authLoading.value = true;
  try {
    await register(regUser.value.trim(), regPass.value);
    message.success("注册成功，请登录");
    authTab.value = "login";
    loginUser.value = regUser.value.trim();
    regPass.value = "";
  } catch (e) {
    message.error(e instanceof Error ? e.message : "注册失败");
  } finally {
    authLoading.value = false;
  }
}

function onLogout() {
  logout();
  syncAuth();
  message.info("已退出");
}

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
      <div class="header-row">
        <div>
          <div class="brand">企业私有 RAG</div>
          <div class="sub">对话检索 · 文档入库（需登录）</div>
        </div>
        <a-button v-if="authed" type="default" ghost @click="onLogout">退出</a-button>
      </div>
    </a-layout-header>

    <a-layout-content v-if="!authed" class="content auth-wrap">
      <a-card title="登录 / 注册" class="auth-card" :bordered="false">
        <a-tabs v-model:activeKey="authTab">
          <a-tab-pane key="login" tab="登录">
            <a-form layout="vertical" @finish="onLogin">
              <a-form-item label="用户名">
                <a-input v-model:value="loginUser" autocomplete="username" />
              </a-form-item>
              <a-form-item label="密码">
                <a-input-password v-model:value="loginPass" autocomplete="current-password" />
              </a-form-item>
              <a-button type="primary" html-type="submit" :loading="authLoading" block>
                登录
              </a-button>
            </a-form>
          </a-tab-pane>
          <a-tab-pane key="register" tab="注册">
            <a-alert
              type="info"
              show-icon
              message="密码至少 8 位；生产环境可关闭自助注册"
              style="margin-bottom: 12px"
            />
            <a-form layout="vertical" @finish="onRegister">
              <a-form-item label="用户名">
                <a-input v-model:value="regUser" autocomplete="username" />
              </a-form-item>
              <a-form-item label="密码">
                <a-input-password v-model:value="regPass" autocomplete="new-password" />
              </a-form-item>
              <a-button type="primary" html-type="submit" :loading="authLoading" block>
                注册
              </a-button>
            </a-form>
          </a-tab-pane>
        </a-tabs>
      </a-card>
    </a-layout-content>

    <a-layout-content v-else class="content">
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
              description="后端使用 Apache Tika 解析 PDF、Word、Excel、PPT、HTML、文本等；纯图片需 OCR 另行配置。请填写服务器可访问的绝对路径。"
              style="margin-bottom: 16px"
            />
            <a-form layout="vertical">
              <a-form-item label="文件绝对路径">
                <a-input
                  v-model:value="absolutePath"
                  placeholder="/path/to/file.pdf"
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
  background: #f0f2f5;
}
.header {
  padding: 16px 24px;
  height: auto;
  background: linear-gradient(90deg, #001529 0%, #003a70 100%);
  color: #fff;
}
.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 960px;
  margin: 0 auto;
}
.brand {
  font-size: 18px;
  font-weight: 600;
}
.sub {
  font-size: 13px;
  opacity: 0.88;
  margin-top: 4px;
}
.content {
  padding: 24px;
  max-width: 960px;
  margin: 0 auto;
  width: 100%;
}
.auth-wrap {
  display: flex;
  justify-content: center;
}
.auth-card {
  width: 100%;
  max-width: 420px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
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
