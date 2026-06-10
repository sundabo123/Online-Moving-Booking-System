<template>
  <div style="width: 600px; margin: 20px auto 0">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>密码修改</span>
        </div>
      </template>

      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-form-item prop="oldPassword" label="旧密码">
          <el-input v-model.trim="formData.oldPassword" type="password" show-password placeholder="请输入旧密码"/>
        </el-form-item>

        <el-form-item prop="newPassword" label="新密码">
          <el-input v-model.trim="formData.newPassword" type="password" show-password placeholder="请输入新密码"/>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {useRouter} from "vue-router";
import http from "@/utils/http.js";
import {passwordRules, requiredRule, validateFormWithAlert} from "@/utils/accountForm.js";

const router = useRouter();
const formRef = ref(null);
const formData = reactive({
  oldPassword: "",
  newPassword: ""
});

const rules = {
  oldPassword: [requiredRule("请输入旧密码")],
  newPassword: passwordRules
};

async function handleSubmit() {
  const valid = await validateFormWithAlert(formRef);
  if (!valid) {
    return;
  }
  const result = await http.post("/common/updatePassword", {...formData});
  if (!result) {
    return;
  }
  localStorage.clear();
  ElMessage.success("密码修改成功，请重新登录");
  router.push("/login");
}
</script>
