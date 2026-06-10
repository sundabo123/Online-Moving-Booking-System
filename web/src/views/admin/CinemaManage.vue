<template>
  <div>
    <el-space direction="vertical" alignment="stretch" style="width: 100%">
      <el-card>
        <el-form ref="searchFormRef" :model="searchForm" inline>
          <el-form-item label="用户名">
            <el-input v-model="searchForm.username" clearable/>
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="searchForm.tel" clearable/>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" clearable placeholder="请选择状态" style="width: 150px">
              <el-option label="启用" value="启用"/>
              <el-option label="禁用" value="禁用"/>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="search">搜索</el-button>
            <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>

        <el-space>
          <el-button type="primary" :icon="Plus" @click="add">新增</el-button>
          <el-button type="danger" :icon="Delete" :disabled="selectionRows.length === 0" @click="batchDelete()">
            批量删除
          </el-button>
        </el-space>
      </el-card>

      <el-card>
        <el-table ref="tableRef" :data="listData" border @selection-change="selectionChange">
          <el-table-column type="selection" width="55"/>
          <el-table-column prop="id" label="ID" width="70"/>
          <el-table-column prop="username" label="用户名"/>
          <el-table-column prop="nickname" label="影院名称"/>
          <el-table-column label="头像" width="90">
            <template #default="{ row }">
              <el-image
                  v-if="row.avatarUrl"
                  style="width: 50px; height: 50px"
                  :src="row.avatarUrl"
                  :preview-src-list="[row.avatarUrl]"
                  :preview-teleported="true"
              />
            </template>
          </el-table-column>
          <el-table-column prop="tel" label="手机号"/>
          <el-table-column prop="email" label="邮箱" width="180"/>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === '启用' ? 'success' : 'danger'">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="address" label="地址" show-overflow-tooltip/>
          <el-table-column prop="label" label="标签" width="200" show-overflow-tooltip/>
          <el-table-column prop="createTime" label="创建时间" width="180"/>
          <el-table-column fixed="right" label="高级操作" width="150">
            <template #default="{ row }">
              <el-button type="success" :icon="RefreshLeft" @click="resetPassword(row)">重置密码</el-button>
            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="200">
            <template #default="{ row, $index }">
              <el-button :icon="Edit" @click="edit($index, row)">编辑</el-button>
              <el-button type="danger" :icon="Delete" @click="deleteOne(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div style="margin-top: 20px">
          <el-pagination
              :current-page="pageInfo.pageNum"
              :page-size="pageInfo.pageSize"
              :total="pageInfo.total"
              background
              layout="total, sizes, prev, pager, next"
              @current-change="currentChange"
              @size-change="sizeChange"
          />
        </div>
      </el-card>
    </el-space>

    <el-dialog v-model="dialogOpen" :title="formData.id ? '编辑影院' : '新增影院'" width="760px">
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-form-item label="头像" prop="avatarUrl">
          <MyUpLoad type="imageCard" :limit="1" :files="formData.avatarUrl" @setFiles="formData.avatarUrl = $event"/>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model.trim="formData.username" :disabled="Boolean(formData.id)" placeholder="请输入用户名"/>
        </el-form-item>
        <el-form-item label="影院名称" prop="nickname">
          <el-input v-model.trim="formData.nickname" placeholder="请输入影院名称"/>
        </el-form-item>
        <el-form-item label="手机号" prop="tel">
          <el-input v-model.trim="formData.tel" placeholder="请输入手机号"/>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model.trim="formData.email" placeholder="请输入邮箱"/>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio label="启用">启用</el-radio>
            <el-radio label="禁用">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model.trim="formData.address" type="textarea" :rows="3" placeholder="请输入影院地址"/>
        </el-form-item>
        <el-form-item label="标签" prop="label">
          <el-input v-model.trim="formData.label" placeholder="请输入影院标签"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" :icon="Check" @click="submit">提交</el-button>
        <el-button :icon="Close" @click="dialogOpen = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/http.js";
import MyUpLoad from "@/components/MyUpload.vue";
import {
  Check,
  Close,
  Delete,
  Edit,
  Plus,
  Refresh,
  RefreshLeft,
  Search
} from "@element-plus/icons-vue";
import {reactive, ref, toRaw} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {
  emailRules,
  nicknameRules,
  requiredRule,
  telRules,
  usernameRules,
  validateFormWithAlert
} from "@/utils/accountForm.js";

const searchFormRef = ref(null);
const tableRef = ref(null);
const formRef = ref(null);

const listData = ref([]);
const selectionRows = ref([]);
const dialogOpen = ref(false);

const pageInfo = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
});

const searchForm = reactive({
  username: "",
  tel: "",
  status: ""
});

const formData = reactive({
  id: null,
  username: "",
  nickname: "",
  avatarUrl: "",
  tel: "",
  email: "",
  status: "启用",
  address: "",
  label: ""
});

const rules = {
  avatarUrl: [requiredRule("请选择头像")],
  username: usernameRules,
  nickname: nicknameRules,
  tel: telRules,
  email: emailRules,
  status: [requiredRule("请选择状态")],
  label: [requiredRule("请输入影院标签")]
};

getPageList();

function getPageList() {
  const params = Object.assign({}, toRaw(searchForm), toRaw(pageInfo));
  request.get("/cinema/page", {params}).then((res) => {
    if (!res) {
      return;
    }
    listData.value = res.data.list;
    pageInfo.total = res.data.total;
  });
}

function currentChange(page) {
  pageInfo.pageNum = page;
  getPageList();
}

function sizeChange(size) {
  pageInfo.pageSize = size;
  getPageList();
}

function search() {
  pageInfo.pageNum = 1;
  getPageList();
}

function resetSearch() {
  searchFormRef.value?.resetFields();
  getPageList();
}

function add() {
  Object.assign(formData, {
    id: null,
    username: "",
    nickname: "",
    avatarUrl: "",
    tel: "",
    email: "",
    status: "启用",
    address: "",
    label: ""
  });
  dialogOpen.value = true;
}

function edit(_, row) {
  Object.assign(formData, row);
  dialogOpen.value = true;
}

async function submit() {
  const valid = await validateFormWithAlert(formRef);
  if (!valid) {
    return;
  }
  const api = formData.id ? request.put("/cinema/update", {...formData}) : request.post("/cinema/add", {...formData});
  const result = await api;
  if (!result) {
    return;
  }
  dialogOpen.value = false;
  ElMessage.success(formData.id ? "影院信息更新成功" : "影院新增成功，默认密码为 12345678");
  getPageList();
}

function selectionChange(rows) {
  selectionRows.value = rows;
}

function deleteOne(row) {
  batchDelete([row]);
}

async function batchDelete(rows = selectionRows.value) {
  const ids = rows.map((item) => item.id);
  if (ids.length === 0) {
    return;
  }
  await ElMessageBox.confirm(`确认删除影院 ID：[${ids.join(", ")}] 吗？`, "提示", {
    type: "warning",
    confirmButtonText: "确认",
    cancelButtonText: "取消"
  });
  const result = await request.delete("/cinema/delBatch", {data: ids});
  if (!result) {
    return;
  }
  tableRef.value?.clearSelection();
  ElMessage.success("删除成功");
  getPageList();
}

async function resetPassword(row) {
  const result = await request.post(`/common/resetPassword?type=CINEMA&id=${row.id}`);
  if (!result) {
    return;
  }
  ElMessage.success("密码已重置为 12345678");
}
</script>
