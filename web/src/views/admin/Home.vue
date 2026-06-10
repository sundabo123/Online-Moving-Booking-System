<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <MovieSalesTotalAmountChart/>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8">
        <el-card>
          <MovieTypeProportionOfChart/>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <MovieRegionProportionOfChart/>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <MovieYearsProportionOfChart/>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
<script setup>
import {defineComponent, ref} from "vue";
import MovieSalesTotalAmountChart from "@/views/admin/chat/MovieSalesTotalAmountChart.vue";
import MovieTypeProportionOfChart from "@/views/admin/chat/MovieTypeProportionOfChart.vue";
import tools from "@/utils/tools.js";
import MovieRegionProportionOfChart from "@/views/admin/chat/MovieRegionProportionOfChart.vue";
import MovieYearsProportionOfChart from "@/views/admin/chat/MovieYearsProportionOfChart.vue";

const currentUser = ref(tools.getCurrentUser())
</script>
