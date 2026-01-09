<template>
  <div id="addQuestionView">
    <h2>{{ updatePage ? "编辑题目" : "创建题目" }}</h2>
    <a-form
      :model="form"
      label-align="right"
      :label-col-props="{ span: 4, style: { paddingRight: '16px' } }"
      :wrapper-col-props="{ span: 20 }"
    >
      <!-- 基本信息 -->
      <a-form-item
        field="title"
        label="标题"
        :rules="[{ required: true, message: '请输入标题' }]"
      >
        <a-input v-model="form.title" placeholder="请输入标题" allow-clear />
      </a-form-item>

      <a-form-item
        field="tags"
        label="标签"
        :rules="[{ required: true, message: '请至少选择一个标签' }]"
      >
        <a-input-tag
          v-model="form.tags"
          placeholder="请选择标签，按回车添加"
          allow-clear
        />
      </a-form-item>

      <!-- 题目内容 -->
      <a-form-item
        field="content"
        label="题目内容"
        :rules="[{ required: true, message: '请输入题目内容' }]"
      >
        <div class="editor-wrapper">
          <MdEditor :value="form.content" :handle-change="onContentChange" />
        </div>
      </a-form-item>

      <!-- 答案 -->
      <a-form-item field="answer" label="答案">
        <div class="editor-wrapper">
          <MdEditor :value="form.answer" :handle-change="onAnswerChange" />
        </div>
      </a-form-item>

      <!-- 判题配置 -->
      <a-form-item label="判题配置" :content-flex="false" :merge-props="false">
        <div class="judge-config-container">
          <a-row :gutter="24">
            <a-col :span="12">
              <a-form-item
                field="judgeConfig.timeLimit"
                label="时间限制"
                :rules="[{ required: true, message: '请输入时间限制' }]"
                :label-col-props="{ span: 6 }"
                :wrapper-col-props="{ span: 18 }"
              >
                <a-input-number
                  v-model="form.judgeConfig.timeLimit"
                  placeholder="请输入时间限制"
                  :min="0"
                  style="width: 100%"
                />
              </a-form-item>
            </a-col>
            <a-col :span="12">
              <a-form-item
                field="judgeConfig.memoryLimit"
                label="内存限制"
                :rules="[{ required: true, message: '请输入内存限制' }]"
                :label-col-props="{ span: 6 }"
                :wrapper-col-props="{ span: 18 }"
              >
                <a-input-number
                  v-model="form.judgeConfig.memoryLimit"
                  placeholder="请输入内存限制"
                  :min="0"
                  style="width: 100%"
                />
              </a-form-item>
            </a-col>
          </a-row>
        </div>
      </a-form-item>

      <!-- 测试用例配置 -->
      <a-form-item
        label="测试用例配置"
        :content-flex="false"
        :merge-props="false"
      >
        <div class="test-cases-container">
          <div
            v-for="(judgeCaseItem, index) of form.judgeCase"
            :key="index"
            class="test-case-item"
          >
            <div class="test-case-header">
              <span class="test-case-title">测试用例 {{ index + 1 }}</span>
              <a-button
                v-if="form.judgeCase.length > 1"
                type="text"
                status="danger"
                size="small"
                @click="handleDelete(index)"
              >
                删除
              </a-button>
            </div>
            <a-row :gutter="16">
              <a-col :span="12">
                <a-form-item
                  :field="`form.judgeCase[${index}].input`"
                  label="输入用例"
                  :rules="[{ required: true, message: '请输入输入用例' }]"
                  :label-col-props="{ span: 6 }"
                  :wrapper-col-props="{ span: 18 }"
                >
                  <a-textarea
                    v-model="judgeCaseItem.input"
                    placeholder="请输入测试输入用例"
                    :auto-size="{ minRows: 3, maxRows: 6 }"
                    allow-clear
                  />
                </a-form-item>
              </a-col>
              <a-col :span="12">
                <a-form-item
                  :field="`form.judgeCase[${index}].output`"
                  label="输出用例"
                  :rules="[{ required: true, message: '请输入输出用例' }]"
                  :label-col-props="{ span: 6 }"
                  :wrapper-col-props="{ span: 18 }"
                >
                  <a-textarea
                    v-model="judgeCaseItem.output"
                    placeholder="请输入测试输出用例"
                    :auto-size="{ minRows: 3, maxRows: 6 }"
                    allow-clear
                  />
                </a-form-item>
              </a-col>
            </a-row>
          </div>
          <div class="add-case-btn">
            <a-button @click="handleAdd" type="dashed" long>
              新增测试用例
            </a-button>
          </div>
        </div>
      </a-form-item>

      <!-- 提交按钮 -->
      <a-form-item>
        <a-space>
          <a-button type="primary" @click="doSubmit" :loading="submitting">
            {{ updatePage ? "保存" : "提交" }}
          </a-button>
          <a-button @click="handleReset">重置</a-button>
        </a-space>
      </a-form-item>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import MdEditor from "@/components/MdEditor.vue";
import { QuestionControllerService } from "../../../generated";
import message from "@arco-design/web-vue/es/message";
import { useRoute } from "vue-router";

const route = useRoute();
const updatePage = route.path.includes("update");
const submitting = ref(false);

let form = ref({
  title: "",
  tags: [],
  answer: "",
  content: "",
  judgeConfig: {
    memoryLimit: 1000,
    timeLimit: 1000,
  },
  judgeCase: [
    {
      input: "",
      output: "",
    },
  ],
});

/**
 * 根据题目 id 获取老的数据
 */
const loadData = async () => {
  const id = route.query.id;
  if (!id) {
    return;
  }
  const res = await QuestionControllerService.getQuestionByIdUsingGet(
    id as any
  );
  if (res.code === 0) {
    form.value = res.data as any;
    // json 转 js 对象
    if (!form.value.judgeCase) {
      form.value.judgeCase = [
        {
          input: "",
          output: "",
        },
      ];
    } else {
      form.value.judgeCase = JSON.parse(form.value.judgeCase as any);
    }
    if (!form.value.judgeConfig) {
      form.value.judgeConfig = {
        memoryLimit: 1000,
        timeLimit: 1000,
      };
    } else {
      form.value.judgeConfig = JSON.parse(form.value.judgeConfig as any);
    }
    if (!form.value.tags) {
      form.value.tags = [];
    } else {
      form.value.tags = JSON.parse(form.value.tags as any);
    }
  } else {
    message.error("加载失败，" + res.message);
  }
};

onMounted(() => {
  loadData();
});

const doSubmit = async () => {
  // 表单验证
  if (!form.value.title?.trim()) {
    message.error("请输入标题");
    return;
  }
  if (!form.value.tags || form.value.tags.length === 0) {
    message.error("请至少添加一个标签");
    return;
  }
  if (!form.value.content?.trim()) {
    message.error("请输入题目内容");
    return;
  }
  if (!form.value.judgeCase || form.value.judgeCase.length === 0) {
    message.error("请至少添加一个测试用例");
    return;
  }

  submitting.value = true;
  try {
    // 区分更新还是创建
    if (updatePage) {
      const res = await QuestionControllerService.updateQuestionUsingPost(
        form.value
      );
      if (res.code === 0) {
        message.success("更新成功");
      } else {
        message.error("更新失败，" + res.message);
      }
    } else {
      const res = await QuestionControllerService.addQuestionUsingPost(
        form.value
      );
      if (res.code === 0) {
        message.success("创建成功");
      } else {
        message.error("创建失败，" + res.message);
      }
    }
  } catch (error) {
    message.error("操作失败，请稍后重试");
  } finally {
    submitting.value = false;
  }
};

/**
 * 新增判题用例
 */
const handleAdd = () => {
  form.value.judgeCase.push({
    input: "",
    output: "",
  });
};

/**
 * 删除判题用例
 */
const handleDelete = (index: number) => {
  if (form.value.judgeCase.length <= 1) {
    message.warning("至少需要保留一个测试用例");
    return;
  }
  form.value.judgeCase.splice(index, 1);
};

/**
 * 重置表单
 */
const handleReset = () => {
  form.value = {
    title: "",
    tags: [],
    answer: "",
    content: "",
    judgeConfig: {
      memoryLimit: 1000,
      timeLimit: 1000,
    },
    judgeCase: [
      {
        input: "",
        output: "",
      },
    ],
  };
  message.success("表单已重置");
};

const onContentChange = (value: string) => {
  form.value.content = value;
};

const onAnswerChange = (value: string) => {
  form.value.answer = value;
};
</script>

<style scoped>
#addQuestionView {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

#addQuestionView h2 {
  margin-bottom: 24px;
  font-size: 24px;
  font-weight: 600;
  color: #1d2129;
}

/* 表单标签样式 */
#addQuestionView :deep(.arco-form-item-label) {
  font-weight: 500;
  color: #1d2129;
}

/* 表单项间距 */
#addQuestionView :deep(.arco-form-item) {
  margin-bottom: 24px;
}

/* 编辑器容器 */
.editor-wrapper {
  width: 100%;
}

/* 判题配置容器 */
.judge-config-container {
  width: 100%;
}

/* 测试用例容器 */
.test-cases-container {
  width: 100%;
}

.test-case-item {
  padding: 16px;
  margin-bottom: 16px;
  background: #fafafa;
  border: 1px solid #e5e6eb;
  border-radius: 4px;
}

.test-case-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e5e6eb;
}

.test-case-title {
  font-weight: 500;
  color: #1d2129;
  font-size: 14px;
}

.add-case-btn {
  margin-top: 8px;
}

/* 输入框统一宽度 */
#addQuestionView :deep(.arco-input),
#addQuestionView :deep(.arco-input-tag),
#addQuestionView :deep(.arco-input-number),
#addQuestionView :deep(.arco-textarea) {
  width: 100%;
}

/* 响应式设计 */
@media (max-width: 768px) {
  #addQuestionView {
    padding: 16px;
  }

  #addQuestionView h2 {
    font-size: 20px;
    margin-bottom: 20px;
  }

  #addQuestionView :deep(.arco-form-item) {
    margin-bottom: 20px;
  }
}
</style>
