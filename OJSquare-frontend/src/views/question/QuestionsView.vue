<template>
  <div id="questionsView">
    <a-form :model="searchParams" layout="inline">
      <a-form-item field="title" label="名称" style="min-width: 240px">
        <a-input v-model="searchParams.title" placeholder="请输入名称" />
      </a-form-item>
      <a-form-item field="tags" label="标签" style="min-width: 240px">
        <a-input-tag v-model="searchParams.tags" placeholder="请输入标签" />
      </a-form-item>
      <a-form-item>
        <a-button type="primary" @click="doSubmit">提交</a-button>
      </a-form-item>
    </a-form>
    <a-divider size="0" />
    <a-table
      :ref="tableRef"
      :columns="columns"
      :data="dataList"
      :pagination="{
        showTotal: true,
        pageSize: searchParams.pageSize,
        current: searchParams.current,
        total,
      }"
      @page-change="onPageChange"
    >
      <template #tags="{ record }">
        <a-space wrap>
          <a-tag v-for="(tag, index) of record.tags" :key="index" color="green"
            >{{ tag }}
          </a-tag>
        </a-space>
      </template>
      <template #acceptedRate="{ record }">
        {{
          `${
            record.submitNum ? record.acceptedNum / record.submitNum : "0"
          }% (${record.acceptedNum}/${record.submitNum})`
        }}
      </template>
      <template #createTime="{ record }">
        {{ moment(record.createTime).format("YYYY-MM-DD") }}
      </template>
      <template #optional="{ record }">
        <div class="question-actions">
          <a-button type="primary" @click="toQuestionPage(record)">
            做题
          </a-button>

          <!-- 点赞 / 收藏区域 -->
          <a-space class="qa-stats" size="16" align="center">
            <!-- 点赞 -->
            <div
              class="qa-action qa-thumb"
              :class="{ active: record.isThumbed }"
              @click.stop="onClickThumb(record)"
            >
              <IconThumbUp v-if="!record.isThumbed" />
              <IconThumbUpFill v-else />
              <span class="qa-count">{{ record.thumbNum ?? 0 }}</span>
            </div>

            <!-- 收藏 -->
            <div
              class="qa-action qa-favorite"
              :class="{ active: record.isFavorited }"
              @click.stop="onClickFavorite(record)"
            >
              <IconStar v-if="!record.isFavorited" />
              <IconStarFill v-else />
              <span class="qa-count">{{ record.favourNum ?? 0 }}</span>
            </div>
          </a-space>
        </div>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watchEffect } from "vue";
import {
  Page_Question_,
  Question,
  QuestionControllerService,
  QuestionQueryRequest,
} from "../../../generated";
import message from "@arco-design/web-vue/es/message";
import * as querystring from "querystring";
import { useRouter } from "vue-router";
import moment from "moment";
import {
  IconThumbUp,
  IconThumbUpFill,
  IconStar,
  IconStarFill,
} from "@arco-design/web-vue/es/icon";

const thumbLoadingMap = ref<Record<number, boolean>>({});
const favoriteLoadingMap = ref<Record<number, boolean>>({});

const tableRef = ref();

const dataList = ref([]);
const total = ref(0);
const searchParams = ref<QuestionQueryRequest>({
  title: "",
  tags: [],
  pageSize: 8,
  current: 1,
});

const loadData = async () => {
  const res = await QuestionControllerService.listQuestionVoByPageUsingPost(
    searchParams.value
  );
  if (res.code === 0) {
    dataList.value = res.data.records;
    total.value = res.data.total;
  } else {
    message.error("加载失败，" + res.message);
  }
};

/**
 * 监听 searchParams 变量，改变时触发页面的重新加载
 */
watchEffect(() => {
  loadData();
});

/**
 * 页面加载时，请求数据
 */
onMounted(() => {
  loadData();
});

// {id: "1", title: "A+ D", content: "新的题目内容", tags: "["二叉树"]", answer: "新的答案", submitNum: 0,…}

const columns = [
  {
    title: "题号",
    dataIndex: "id",
  },
  {
    title: "题目名称",
    dataIndex: "title",
  },
  {
    title: "标签",
    slotName: "tags",
  },
  {
    title: "通过率",
    slotName: "acceptedRate",
  },
  {
    title: "创建时间",
    slotName: "createTime",
  },
  {
    slotName: "optional",
  },
];

const onPageChange = (page: number) => {
  searchParams.value = {
    ...searchParams.value,
    current: page,
  };
};

const router = useRouter();

/**
 * 跳转到做题页面
 * @param question
 */
const toQuestionPage = (question: Question) => {
  router.push({
    path: `/view/question/${question.id}`,
  });
};

/**
 * 确认搜索，重新加载数据
 */
const doSubmit = () => {
  // 这里需要重置搜索页号
  searchParams.value = {
    ...searchParams.value,
    current: 1,
  };
};
const onClickThumb = async (record: any) => {
  const id = record.id;
  if (!id) return;
  if (thumbLoadingMap.value[id]) return;
  thumbLoadingMap.value[id] = true;
  try {
    const isThumbed = record.isThumbed;
    const res = isThumbed
      ? await QuestionControllerService.unThumbUsingPost(id)
      : await QuestionControllerService.doThumbUsingPost(id);
    if (res.code === 0) {
      const delta = isThumbed ? -1 : 1;
      record.isThumbed = !isThumbed;
      record.thumbNum = Math.max(0, (record.thumbNum || 0) + delta);
      message.success(isThumbed ? "已取消点赞" : "点赞成功");
    } else if (res.code === 40100) {
      message.warning("请先登录");
    } else {
      message.error(res.message || "操作失败");
    }
  } catch (e) {
    message.error("请求失败，请稍后重试");
  } finally {
    thumbLoadingMap.value[id] = false;
  }
};
const onClickFavorite = async (record: any) => {
  const id = record.id;
  if (!id) return;
  if (favoriteLoadingMap.value[id]) return;
  favoriteLoadingMap.value[id] = true;
  try {
    const isFavorited = record.isFavorited;
    const res = isFavorited
      ? await QuestionControllerService.unFavoriteUsingPost(id)
      : await QuestionControllerService.doFavoriteUsingPost(id);
    if (res.code === 0) {
      const delta = isFavorited ? -1 : 1;
      record.isFavorited = !isFavorited;
      record.favourNum = Math.max(0, (record.favourNum || 0) + delta);
      message.success(isFavorited ? "已取消收藏" : "收藏成功");
    } else if (res.code === 40100) {
      message.warning("请先登录");
    } else {
      message.error(res.message || "操作失败");
    }
  } catch (e) {
    message.error("请求失败，请稍后重试");
  } finally {
    favoriteLoadingMap.value[id] = false;
  }
};
</script>

<style scoped>
#questionsView {
  max-width: 1280px;
  margin: 0 auto;
}

#questionsView {
  max-width: 1280px;
  margin: 0 auto;
}
.question-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 16px; /* 做题 与 点赞/收藏 之间的间隔 */
}
.qa-stats {
  display: flex;
  align-items: center;
}
.qa-action {
  display: inline-flex;
  align-items: center;
  justify-content: center; /* 图标 + 数字 居中 */
  width: 60px; /* 固定宽度，彻底消除抖动 */
  box-sizing: border-box;
  cursor: pointer;
  font-size: 13px;
  color: #6b7280; /* 默认灰色 */
  gap: 4px;
}
.qa-action .arco-icon {
  font-size: 16px;
}
/* 已点赞：红色填充图标 */
.qa-action.active.qa-thumb {
  color: #f53f3f;
}
/* 已收藏：黄色填充图标 */
.qa-action.active.qa-favorite {
  color: #f7b500;
}
</style>
