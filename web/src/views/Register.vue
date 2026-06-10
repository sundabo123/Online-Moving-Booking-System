<template>
  <div class="main-context">
    <el-card class="box-card">
      <el-space direction="vertical" style="width: 100%" size="large">
        <el-space>
          <img src="../assets/logo.png" width="55" alt="logo">
          <el-space direction="vertical" style="width: 100%" size="small">
            <h2>电影售票管理系统</h2>
          </el-space>
        </el-space>

        <el-form ref="formRef" :model="formData" :rules="rules" label-width="90px">
          <el-form-item label="头像" prop="avatarUrl">
            <MyUpLoad type="imageCard" :limit="1" :files="formData.avatarUrl"
                      @setFiles="formData.avatarUrl = $event"/>
          </el-form-item>

          <el-form-item label="用户类型" prop="type">
            <el-select v-model="formData.type" placeholder="请选择用户类型" style="width: 100%">
              <el-option label="普通用户" value="USER"/>
              <el-option label="影院" value="CINEMA"/>
            </el-select>
          </el-form-item>

          <el-form-item label="用户名" prop="username">
            <el-input v-model.trim="formData.username" placeholder="请输入用户名"/>
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input v-model.trim="formData.password" show-password placeholder="请输入密码"/>
          </el-form-item>

          <el-form-item label="昵称" prop="nickname">
            <el-input v-model.trim="formData.nickname" placeholder="请输入昵称"/>
          </el-form-item>

          <el-form-item label="手机号" prop="tel">
            <el-input v-model.trim="formData.tel" placeholder="请输入手机号"/>
          </el-form-item>

          <el-form-item label="验证码" prop="code">
            <div class="code-row">
              <el-input v-model.trim="formData.code" placeholder="请输入验证码"/>
              <el-button :disabled="countdown > 0 || sendingCode" @click="sendCode">
                {{ countdown > 0 ? `${countdown}s后重发` : "发送验证码" }}
              </el-button>
            </div>
          </el-form-item>

          <el-form-item v-if="formData.type === 'CINEMA'" label="影院标签" prop="label">
            <el-input v-model.trim="formData.label" type="textarea" :rows="2" placeholder="请输入影院标签"/>
          </el-form-item>

          <el-form-item v-if="formData.type === 'CINEMA'" label="地址" prop="address">
            <el-input v-model.trim="formData.address" type="textarea" :rows="2" placeholder="请输入影院地址"/>
          </el-form-item>

          <el-form-item>
            <el-space direction="vertical" alignment="stretch" style="width: 100%">
              <el-button type="success" @click="submitForm">注册</el-button>
              <router-link to="/login" class="link-button">已有账号？去登录</router-link>
            </el-space>
          </el-form-item>
        </el-form>
      </el-space>
    </el-card>
  </div>
</template>

<script setup>
import {onBeforeUnmount, reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {useRouter} from "vue-router";
import http from "@/utils/http.js";
import MyUpLoad from "@/components/MyUpload.vue";
import {
  codeRules,
  nicknameRules,
  passwordRules,
  requiredRule,
  showDebugCodeIfNeeded,
  showValidationAlert,
  telRules,
  usernameRules,
  validateFormWithAlert,
  validateTelValue
} from "@/utils/accountForm.js";

const router = useRouter();
const formRef = ref(null);
const countdown = ref(0);
const sendingCode = ref(false);
let countdownTimer = null;

const formData = reactive({
  type: "USER",
  username: "",
  nickname: "",
  avatarUrl: "",
  password: "",
  tel: "",
  code: "",
  label: "",
  address: ""
});

const rules = {
  avatarUrl: [requiredRule("请选择头像")],
  type: [requiredRule("请选择用户类型")],
  username: usernameRules,
  password: passwordRules,
  nickname: nicknameRules,
  tel: telRules,
  code: codeRules,
  label: [
    {
      validator: (_, value, callback) => {
        if (formData.type === "CINEMA" && !(value || "").trim()) {
          callback(new Error("请输入影院标签"));
          return;
        }
        callback();
      },
      trigger: ["blur", "change"]
    }
  ]
};

async function sendCode() {
  if (countdown.value > 0 || sendingCode.value) {
    return;
  }
  try {
    validateTelValue(formData.tel);
  } catch (error) {
    await showValidationAlert(error.message);
    return;
  }

  sendingCode.value = true;
  const result = await http.post("/common/sendVerificationCode", {
    type: formData.type,
    tel: formData.tel,
    scene: "REGISTER"
  });
  sendingCode.value = false;
  if (!result) {
    return;
  }
  ElMessage.success("验证码已发送");
  startCountdown(result.data?.cooldownSeconds || 60);
  await showDebugCodeIfNeeded(result);
}

async function submitForm() {
  const valid = await validateFormWithAlert(formRef);
  if (!valid) {
    return;
  }
  const result = await http.put("/common/register", {...formData});
  if (!result) {
    return;
  }
  ElMessage.success("注册成功，正在跳转登录页");
  router.push("/login");
}

function startCountdown(seconds) {
  clearCountdown();
  countdown.value = seconds;
  countdownTimer = window.setInterval(() => {
    countdown.value -= 1;
    if (countdown.value <= 0) {
      clearCountdown();
    }
  }, 1000);
}

function clearCountdown() {
  if (countdownTimer) {
    window.clearInterval(countdownTimer);
    countdownTimer = null;
  }
  countdown.value = 0;
}

onBeforeUnmount(() => {
  clearCountdown();
});
</script>

<style scoped>
.main-context {
  min-height: 100vh;
  background: url("../assets/login.jpeg") no-repeat center center fixed;
  background-size: cover;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  color: white;
}

.box-card {
  width: 520px;
  margin: 0 auto;
}

.code-row {
  display: flex;
  gap: 12px;
  width: 100%;
}

.code-row .el-input {
  flex: 1;
}

.link-button {
  color: var(--el-color-primary);
  text-decoration: none;
  text-align: right;
}
</style>
