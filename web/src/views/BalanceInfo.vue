<template>
  <div style="width: 600px; margin: 0 auto; padding: 20px">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>余额充值</span>
        </div>
      </template>

      <el-space direction="vertical" alignment="start">
        <el-statistic title="当前余额" :value="userInfo.balance || 0"/>
        <el-button type="primary" @click="topUp">扫码充值</el-button>
      </el-space>
    </el-card>

    <el-dialog v-model="dialogVisible" title="请扫码完成支付" width="420px" @close="stopPolling">
      <div v-if="payOrder.qrCodeBase64" class="pay-dialog">
        <img :src="payOrder.qrCodeBase64" alt="支付二维码" class="pay-qrcode">
        <p>订单号：{{ payOrder.orderNo }}</p>
        <p>充值金额：{{ payOrder.amount }} 元</p>
        <p v-if="payOrder.expireTime">失效时间：{{ payOrder.expireTime }}</p>
        <el-alert
            v-if="payOrder.mockMode"
            title="当前为开发模式，未配置正式支付宝参数时会使用模拟扫码链接。"
            type="info"
            :closable="false"
            show-icon
        />
      </div>

      <template #footer>
        <el-button v-if="payOrder.mockMode && payOrder.mockConfirmUrl" @click="openMockConfirmUrl">
          模拟扫码完成支付
        </el-button>
        <el-button @click="dialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {onBeforeUnmount, reactive, ref} from "vue";
import http from "@/utils/http.js";
import {ElMessage, ElMessageBox} from "element-plus";

const userInfo = ref({});
const dialogVisible = ref(false);
const payOrder = reactive({
  orderNo: "",
  amount: "",
  status: "",
  qrCodeBase64: "",
  expireTime: "",
  mockMode: false,
  mockConfirmUrl: ""
});

let pollTimer = null;

load();

function load() {
  http.get("/common/currentUser").then((res) => {
    if (!res) {
      return;
    }
    userInfo.value = res.data;
  });
}

async function topUp() {
  try {
    const {value} = await ElMessageBox.prompt("请输入充值金额", "余额充值", {
      confirmButtonText: "去支付",
      cancelButtonText: "取消",
      inputPattern: /^[1-9]\d*$/,
      inputErrorMessage: "请输入正整数金额"
    });
    const result = await http.post("/user/topUp/create", {
      amount: value
    });
    if (!result) {
      return;
    }
    Object.assign(payOrder, result.data);
    dialogVisible.value = true;
    startPolling();
  } catch (error) {
    if (error === "cancel") {
      return;
    }
  }
}

function startPolling() {
  stopPolling();
  pollTimer = window.setInterval(async () => {
    const result = await http.get(`/user/topUp/status/${payOrder.orderNo}`);
    if (!result) {
      return;
    }
    Object.assign(payOrder, result.data);
    if (payOrder.status === "PAID") {
      stopPolling();
      dialogVisible.value = false;
      ElMessage.success("充值成功");
      load();
      return;
    }
    if (payOrder.status === "CLOSED") {
      stopPolling();
      ElMessage.warning("当前充值订单已关闭，请重新发起充值");
    }
  }, 3000);
}

function stopPolling() {
  if (pollTimer) {
    window.clearInterval(pollTimer);
    pollTimer = null;
  }
}

function openMockConfirmUrl() {
  if (!payOrder.mockConfirmUrl) {
    return;
  }
  window.open(payOrder.mockConfirmUrl, "_blank");
}

onBeforeUnmount(() => {
  stopPolling();
});
</script>

<style scoped>
.pay-dialog {
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: center;
  text-align: center;
}

.pay-qrcode {
  width: 260px;
  height: 260px;
  object-fit: contain;
}
</style>
