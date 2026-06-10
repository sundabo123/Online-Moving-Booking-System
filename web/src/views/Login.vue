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

        <el-form ref="formRef" :model="formData" :rules="rules" label-width="0">
          <el-form-item prop="username">
            <el-input v-model.trim="formData.username" :prefix-icon="User" placeholder="请输入用户名"/>
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model.trim="formData.password" :prefix-icon="Lock" show-password placeholder="请输入密码"/>
          </el-form-item>

          <el-form-item prop="type">
            <el-select v-model="formData.type" placeholder="请选择用户类型" style="width: 100%">
              <el-option label="管理员" value="ADMIN"/>
              <el-option label="普通用户" value="USER"/>
              <el-option label="影院" value="CINEMA"/>
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-space direction="vertical" alignment="stretch" style="width: 100%">
              <el-button type="primary" @click="submitForm">登录</el-button>
              <router-link to="/register" class="link-button">没有账号？去注册</router-link>
              <router-link to="/retrievePassword" class="link-button">忘记密码</router-link>
            </el-space>
          </el-form-item>
        </el-form>
      </el-space>
    </el-card>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {Lock, User} from "@element-plus/icons-vue";
import http from "@/utils/http.js";
import {requiredRule, validateFormWithAlert} from "@/utils/accountForm.js";

const formRef = ref(null);
const formData = reactive({
  username: "",
  password: "",
  type: "ADMIN"
});

const rules = {
  username: [requiredRule("请输入用户名")],
  password: [requiredRule("请输入密码")],
  type: [requiredRule("请选择用户类型")]
};

async function submitForm() {
  const valid = await validateFormWithAlert(formRef);
  if (!valid) {
    return;
  }
  const result = await http.post("/common/login", {...formData});
  if (!result) {
    return;
  }
  localStorage.setItem("token", result.data);
  const currentUserResponse = await http.get("/common/currentUser");
  if (!currentUserResponse) {
    return;
  }
  localStorage.setItem("currentUser", JSON.stringify(currentUserResponse.data));
  ElMessage.success("登录成功，正在跳转");
  if (currentUserResponse.data.type !== "USER") {
    window.location.href = "/admin/home";
  } else {
    window.location.href = "/";
  }
}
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
  width: 360px;
  margin: 0 auto;
}

.link-button {
  color: var(--el-color-primary);
  text-decoration: none;
  text-align: right;
}
</style>
