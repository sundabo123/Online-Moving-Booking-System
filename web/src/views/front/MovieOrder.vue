<template>
  <div style="width: 70%;margin: 0 auto;margin-top: 20px">
    <el-card>
      <el-tabs v-model="searchForm.status" @tab-change="getPageList">
        <el-tab-pane label="全部" name=""></el-tab-pane>
        <el-tab-pane label="待支付" name="待支付"></el-tab-pane>
        <el-tab-pane label="待取票" name="待取票"></el-tab-pane>
        <el-tab-pane label="已完成" name="已完成"></el-tab-pane>
      </el-tabs>
      
      <!-- 替换表格为卡片布局 -->
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="(item, index) in listData" :key="index" style="margin-bottom: 20px">
          <el-card shadow="hover" :body-style="{ padding: '10px' }">
            <template #header>
              <div style="display: flex; justify-content: space-between; align-items: center">
                <span>{{ item.movieName }}</span>
                <el-tag v-if="item.status==='待支付'" type="warning">{{ item.status }}</el-tag>
                <el-tag v-else-if="item.status==='待取票'" type="info">{{ item.status }}</el-tag>
                <el-tag v-else-if="item.status==='待收货'" type="primary">{{ item.status }}</el-tag>
                <el-tag v-else-if="item.status==='已完成'" type="success">{{ item.status }}</el-tag>
              </div>
            </template>
            <!-- 添加电影主图 -->
            <div style="text-align: center; margin-bottom: 10px">
              <el-image 
              :src="item.movieMainImg" 
                style="height: 150px; object-fit: cover;"
                fit="cover"
              ></el-image>
            </div>
            
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="影院名称">{{ item.cinemaName }}</el-descriptions-item>
              <el-descriptions-item label="影厅名称">{{ item.movieRoomName }}</el-descriptions-item>
              <el-descriptions-item label="开始时间">{{ item.startTime }}</el-descriptions-item>
              <el-descriptions-item label="结束时间">{{ item.endTime }}</el-descriptions-item>
              <el-descriptions-item label="价格">{{ item.price }}</el-descriptions-item>
              <el-descriptions-item label="座位">{{ item.numberOfX }}列 x {{ item.numberOfY }}行</el-descriptions-item>
            </el-descriptions>
            <div style="margin-top: 10px; display: flex; justify-content: flex-end; gap: 5px">
              <el-button type="primary" size="small" v-if="item.status==='待支付'" @click="pay(item)">付款</el-button>
              <el-popconfirm title="确认取消订单吗?" @confirm="cancel(item)">
                <template #reference>
                  <el-button type="danger" size="small" v-if="item.status==='待支付'">取消</el-button>
                </template>
              </el-popconfirm>
              <el-button type="success" size="small" v-if="item.status==='待取票'" @click="confirm(item)">取票</el-button>
              <el-button type="primary" size="small" @click="showAddEvaluate(item)"
                         v-if="!item.orderEvaluateId&&item.status==='已完成'">
                写评价
              </el-button>
              <el-button type="success" size="small" v-if="item.orderEvaluateId" @click="showEvaluate(item)">查看评价
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <div style="margin-top: 20px">
        <el-pagination
            @current-change="currentChange"
            @size-change="sizeChange"
            :page-size="pageInfo.pageSize"
            :current-page="pageInfo.pageNum"
            background
            layout="total,sizes, prev, pager, next"
            :total="pageInfo.total">
        </el-pagination>
      </div>
    </el-card>
  </div>

  <!-- 保持原有的对话框不变 -->
  <el-dialog
      v-model="movieOrderEvaluateDialogVisible"
      v-if="!movieOrderEvaluate.id"
      title="评价"
      width="800"
  >
    <!-- 保持原有内容不变 -->
    <el-form :model="movieOrderEvaluate" label-width="80px">
      <el-form-item label="评分">
        <el-rate
            v-model="movieOrderEvaluate.rate"
            show-score
            text-color="#ff9900"
            score-template="{value} 分"
        />
      </el-form-item>
      <el-form-item label="详细内容">
        <el-input v-model="movieOrderEvaluate.content" type="textarea"/>
      </el-form-item>
      <el-form-item label="">
        <el-button type="primary" @click="addEvaluate">提交</el-button>
        <el-button @click="movieOrderEvaluateDialogVisible=false">取消</el-button>
      </el-form-item>
    </el-form>
  </el-dialog>


  <el-dialog
      v-model="movieOrderEvaluateDialogVisible"
      v-if="movieOrderEvaluate.id"
      title="评价详情"
      width="500"
  >
    <el-descriptions title="" column="1">
      <el-descriptions-item label="评分">
        <el-rate
            v-model="movieOrderEvaluate.rate"
            disabled
            show-score
            text-color="#ff9900"
            score-template="{value} 分"
        />
      </el-descriptions-item>
      <el-descriptions-item label="详细内容">{{ movieOrderEvaluate.content }}</el-descriptions-item>
      <el-descriptions-item label="评价时间">{{ movieOrderEvaluate.createTime }}</el-descriptions-item>
    </el-descriptions>
  </el-dialog>
</template>

<script setup>
// 保持原有的脚本部分不变
import request from "@/utils/http.js";
import {Check, Close, Delete, Edit, Refresh, Plus, Search} from '@element-plus/icons-vue'
import {ref, toRaw} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";

const tableComponents = ref();
const listData = ref([]);
const pageInfo = ref({
  //当前页
  pageNum: 1,
  //分页大小
  pageSize: 10,
  //总条数
  total: 0
});
const searchForm = ref({
  status: ""
});

getPageList()

/**
 * 获取分页数据
 */
function getPageList() {
  let data = Object.assign(toRaw(searchForm.value), toRaw(pageInfo.value))
  request.get("/movieOrder/page", {
    params: data
  }).then(res => {
    listData.value = res.data.list
    pageInfo.value.total = res.data.total
  })
}

/**
 * 选择分页
 * @param e
 */
function currentChange(e) {
  pageInfo.value.pageNum = e
  getPageList()
}

/**
 * 改变分页数量
 * @param e
 */
function sizeChange(e) {
  pageInfo.value.pageSize = e
  getPageList()
  console.log(e)
}

function pay(row) {
  request.post("/movieOrder/pay/" + row.id).then(res => {
    if (!res) {
      return
    }
    ElMessage({
      message: "操作成功",
      type: 'success'
    });
    getPageList();
  })
}

function cancel(row) {
  request.post("/movieOrder/cancel/" + row.id).then(res => {
    if (!res) {
      return
    }
    ElMessage({
      message: "操作成功",
      type: 'success'
    });
    getPageList();
  })
}

function confirm(row) {
  request.post("/movieOrder/confirm/" + row.id).then(res => {
    if (!res) {
      return
    }
    ElMessage({
      message: "操作成功",
      type: 'success'
    });
    getPageList();
  })
}


const movieOrderEvaluateDialogVisible = ref(false)
const movieOrderEvaluate = ref({})

function showAddEvaluate(row) {
  movieOrderEvaluate.value = {}
  movieOrderEvaluate.value.movieOrderId = row.id
  movieOrderEvaluate.value.movieId = row.movieId
  movieOrderEvaluateDialogVisible.value = true
}

function addEvaluate() {
  request.post("/movieOrderEvaluate/add", movieOrderEvaluate.value).then(res => {
    if (!res) {
      return
    }
    movieOrderEvaluateDialogVisible.value = false
    ElMessage({
      message: "评价成功",
      type: 'success'
    });
    getPageList()
  })
}


function showEvaluate(row) {
  request.get("/movieOrderEvaluate/selectById/" + row.orderEvaluateId).then(res => {
    movieOrderEvaluate.value = res.data
    movieOrderEvaluateDialogVisible.value = true
  })
}
</script>

<style scoped>
</style>
