<template>
  <div id="solutionAddView">
    <a-card class="solution-card" title="发布题解">
      <a-form :model="form" label-align="left" auto-label-width>
        <!-- 选择题目 -->
        <a-form-item field="questionid" label="关联题目">
          <a-select
            v-model="form.questionid"
            placeholder="请选择要发布题解的题目"
            allow-search
            :loading="questionsLoading"
            @search="searchQuestions"
          >
            <a-option
              v-for="question in questions"
              :key="question.id"
              :value="question.id"
              :label="question.title"
            >
              <div class="question-option">
                <span class="question-title">{{ question.title }}</span>
                <a-tag v-if="question.tags && question.tags[0]" size="small">
                  {{ question.tags[0] }}
                </a-tag>
              </div>
            </a-option>
          </a-select>
        </a-form-item>

        <!-- 题解标题 -->
        <a-form-item field="title" label="题解标题">
          <a-input
            v-model="form.title"
            placeholder="请输入题解标题，如：HashMap 解法详解"
            :max-length="100"
            show-word-limit
          />
        </a-form-item>

        <!-- 编程语言 -->
        <a-form-item field="language" label="编程语言">
          <a-select v-model="form.language" placeholder="请选择编程语言">
            <a-option value="Java">Java</a-option>
            <a-option value="Python">Python</a-option>
            <a-option value="C++">C++</a-option>
            <a-option value="JavaScript">JavaScript</a-option>
            <a-option value="Go">Go</a-option>
            <a-option value="Rust">Rust</a-option>
          </a-select>
        </a-form-item>

        <!-- 题解内容（Markdown） -->
        <a-form-item
          field="content"
          label="题解内容"
          content-class="content-editor"
        >
          <div class="editor-wrapper">
            <a-tabs default-active-key="edit">
              <a-tab-pane key="edit" title="编辑">
                <MdEditor
                  :value="form.content"
                  :handle-change="onContentChange"
                  :mode="'edit'"
                />
              </a-tab-pane>
              <a-tab-pane key="preview" title="预览">
                <MdViewer :value="form.content" />
              </a-tab-pane>
            </a-tabs>
          </div>
        </a-form-item>

        <!-- 代码示例 -->
        <a-form-item field="code" label="代码示例">
          <CodeEditor
            :value="form.code"
            :language="form.language?.toLowerCase() || 'java'"
            :handle-change="onCodeChange"
          />
        </a-form-item>

        <!-- 复杂度 -->
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item field="timecomplexity" label="时间复杂度">
              <a-input v-model="form.timecomplexity" placeholder="如：O(n)" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item field="spacecomplexity" label="空间复杂度">
              <a-input v-model="form.spacecomplexity" placeholder="如：O(1)" />
            </a-form-item>
          </a-col>
        </a-row>

        <!-- 操作按钮 -->
        <a-form-item>
          <a-space size="large">
            <a-button
              type="outline"
              @click="handleSaveDraft"
              :loading="submitting"
            >
              保存草稿
            </a-button>
            <a-button
              type="primary"
              @click="handlePublish"
              :loading="submitting"
            >
              发布题解
            </a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import {
  SolutionControllerService,
  QuestionControllerService,
  type SolutionAddRequest,
  type Question,
} from "../../../generated";
import { Message } from "@arco-design/web-vue";
import MdEditor from "@/components/MdEditor.vue";
import MdViewer from "@/components/MdViewer.vue";
import CodeEditor from "@/components/CodeEditor.vue";

const router = useRouter();

// 表单数据
const form = ref<SolutionAddRequest>({
  questionid: undefined,
  title: "",
  content: "## 题解思路\n\n## 代码实现\n\n## 复杂度分析\n",
  language: "Java",
  code: "",
  timecomplexity: "",
  spacecomplexity: "",
  status: 1, // 默认已发布
});

// 题目列表
const questions = ref<Question[]>([]);
const questionsLoading = ref(false);

// 提交状态
const submitting = ref(false);

// 加载题目列表
const loadQuestions = async (searchText = "") => {
  questionsLoading.value = true;
  try {
    const res = await QuestionControllerService.listQuestionByPageUsingPost({
      current: 1,
      pageSize: 20,
      title: searchText,
      sortField: "createTime",
      sortOrder: "descend",
    });

    if (res.code === 0 && res.data) {
      questions.value = res.data.records || [];
    }
  } catch (error) {
    console.error("加载题目列表失败", error);
  } finally {
    questionsLoading.value = false;
  }
};

// 搜索题目
const searchQuestions = (searchText: string) => {
  loadQuestions(searchText);
};

// 内容变化
const onContentChange = (value: string) => {
  form.value.content = value;
};

// 代码变化
const onCodeChange = (value: string) => {
  form.value.code = value;
};

// 保存草稿
const handleSaveDraft = async () => {
  form.value.status = 0; // 草稿状态
  await submitSolution();
};

// 发布题解
const handlePublish = async () => {
  form.value.status = 1; // 已发布
  await submitSolution();
};

// 提交题解
const submitSolution = async () => {
  // 表单验证
  if (!form.value.questionid) {
    Message.error("请选择题目");
    return;
  }
  if (!form.value.title) {
    Message.error("请输入题解标题");
    return;
  }
  if (!form.value.content) {
    Message.error("请输入题解内容");
    return;
  }

  submitting.value = true;
  try {
    const res = await SolutionControllerService.addSolutionUsingPost(
      form.value
    );

    if (res.code === 0) {
      Message.success(form.value.status === 0 ? "保存草稿成功" : "发布成功");
      // 跳转到首页或题解详情页
      router.push("/");
    } else {
      Message.error(res.message || "提交失败");
    }
  } catch (error) {
    console.error("提交题解失败", error);
    Message.error("提交失败");
  } finally {
    submitting.value = false;
  }
};

// 页面加载时获取题目列表
onMounted(() => {
  loadQuestions();

  // 如果 URL 中有题目 ID，自动选中
  const questionId = router.currentRoute.value.query.questionId;
  if (questionId) {
    form.value.questionid = Number(questionId);
  }
});
</script>

<style scoped>
#solutionAddView {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.solution-card {
  margin-bottom: 24px;
}

.question-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.editor-wrapper {
  width: 100%;
  min-height: 500px;
}

:deep(.content-editor) {
  width: 100%;
}

:deep(.arco-form-item-content-flex) {
  flex-direction: column;
  align-items: stretch;
}
</style>
