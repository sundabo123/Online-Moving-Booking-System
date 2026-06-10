<template>
  <div class="cinema-list-container" style="width: 75%;margin: 0 auto;">
    <el-space direction="vertical" alignment="left" style="width: 100%" :size="20">
  
      
      <!-- 卡片模式展示影院列表 -->
      <div class="cinema-cards-container">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="(item, index) in listData" :key="item.id" class="cinema-card-col">
            <el-card class="cinema-card" shadow="hover" @click="router.push('/cinemaDetails/'+item.id)">
              <div class="cinema-card-header">
                <div class="cinema-avatar">
                  <el-image 
                    v-if="item.avatarUrl" 
                    :src="item.avatarUrl" 
                    fit="cover"
                    :preview-src-list="[item.avatarUrl]"
                    :preview-teleported="true">
                  </el-image>
                  <div v-else class="avatar-placeholder">
                    <el-icon><User /></el-icon>
                  </div>
                </div>
                <div class="cinema-info">
                  <h3 class="cinema-name">{{ item.nickname }}</h3>

                </div>
              </div>
              
              <div class="cinema-card-content">
                <div class="info-item">
                  <el-icon><Phone /></el-icon>
                  <span>{{ item.tel || '暂无电话' }}</span>
                </div>
                <div class="info-item">
                  <el-icon><Message /></el-icon>
                  <span>{{ item.email || '暂无邮箱' }}</span>
                </div>
                <div class="info-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ item.address || '暂无地址' }}</span>
                </div>
                <div class="info-item">
                  <el-icon><PriceTag /></el-icon>
                  <el-space wrap>
                    <el-tag type="primary" effect="plain" v-for="label in item.label.split(',')">{{ label }}</el-tag>
                    </el-space> 
                </div>
            
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-space>
  </div>
</template>

<script setup>
import request from "@/utils/http.js";
import {User, Phone, Message, Location, PriceTag, Calendar} from '@element-plus/icons-vue'
import {ref, toRaw} from "vue";
import router from "@/router/index.js";

const listData = ref([]);
const pageInfo = ref({
  //当前页
  pageNum: 1,
  //分页大小
  pageSize: 999, // 设置一个较大的值，不使用分页
  //总条数
  total: 0
});


getPageList()

/**
 * 获取分页数据
 */
function getPageList() {
  request.get("/cinema/page", {
    params: pageInfo.value
  }).then(res => {
    listData.value = res.data.list
    pageInfo.value.total = res.data.total
  })
}

</script>

<style scoped>
.cinema-list-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
  border-radius: 8px;
  transition: all 0.3s;
}

.cinema-cards-container {
  width: 100%;
}

.cinema-card-col {
  margin-bottom: 20px;
}

.cinema-card {
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
}

.cinema-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.cinema-card-header {
  display: flex;
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.cinema-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 15px;
  background-color: #f5f7fa;
  display: flex;
  justify-content: center;
  align-items: center;
}

.cinema-avatar .el-image {
  width: 100%;
  height: 100%;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 30px;
  color: #909399;
}

.cinema-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.cinema-name {
  margin: 0 0 5px 0;
  font-size: 18px;
  font-weight: bold;
}

.cinema-nickname {
  margin: 0 0 10px 0;
  color: #606266;
  font-size: 14px;
}

.cinema-card-content {
  padding: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  color: #606266;
}

.info-item .el-icon {
  margin-right: 8px;
  font-size: 16px;
  color: #409EFF;
}

.info-item span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
