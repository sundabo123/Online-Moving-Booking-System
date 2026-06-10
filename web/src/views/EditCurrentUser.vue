<template>
  <div style="width: 600px; margin: 20px auto 0">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>个人信息修改</span>
        </div>
      </template>

      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-form-item prop="avatarUrl" label="头像">
          <MyUpLoad type="imageCard" :limit="1" :files="formData.avatarUrl"
                    @setFiles="formData.avatarUrl = $event"/>
        </el-form-item>

        <el-form-item prop="username" label="用户名">
          <el-input v-model="formData.username" disabled/>
        </el-form-item>

        <el-form-item prop="nickname" label="昵称">
          <el-input v-model.trim="formData.nickname" placeholder="请输入昵称"/>
        </el-form-item>

        <el-form-item prop="email" label="邮箱">
          <el-input v-model.trim="formData.email" placeholder="请输入邮箱"/>
        </el-form-item>

        <el-form-item prop="tel" label="手机号">
          <el-input v-model.trim="formData.tel" placeholder="请输入手机号"/>
        </el-form-item>

        <el-form-item v-if="formData.type === 'CINEMA'" prop="label" label="影院标签">
          <el-input v-model.trim="formData.label" type="textarea" :rows="2" placeholder="请输入影院标签"/>
        </el-form-item>

        <el-form-item v-if="formData.type === 'CINEMA'" prop="address" label="影院地址">
          <el-input v-model.trim="formData.address" type="textarea" :rows="2" placeholder="请输入影院地址"/>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import http from "@/utils/http.js";
import utils from "@/utils/tools.js";
import MyUpLoad from "@/components/MyUpload.vue";
import {
  emailRules,
  nicknameRules,
  telRules,
  validateFormWithAlert
} from "@/utils/accountForm.js";

const formRef = ref(null);
const formData = reactive({
  id: "",
  type: "",
  username: "",
  nickname: "",
  avatarUrl: "",
  email: "",
  tel: "",
  label: "",
  address: ""
});

const rules = {
  nickname: nicknameRules,
  email: emailRules,
  tel: telRules,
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

load();

function load() {
  Object.assign(formData, utils.getCurrentUser());
}

async function handleSubmit() {
  const valid = await validateFormWithAlert(formRef);
  if (!valid) {
    return;
  }
  const result = await http.post("/common/updateCurrentUser", {...formData});
  if (!result) {
    return;
  }
  const currentUserResponse = await http.get("/common/currentUser");
  if (!currentUserResponse) {
    return;
  }
  localStorage.setItem("currentUser", JSON.stringify(currentUserResponse.data));
  Object.assign(formData, currentUserResponse.data);
  ElMessage.success("个人信息修改成功");
}
</script>
