<template>
  <div class="rich-editor">
    <!-- 工具栏 - 使用文字代替图标 -->
    <div class="editor-toolbar" v-if="showToolbar">
      <el-button-group>
        <el-button size="small" @click="execCommand('bold')" title="加粗">
          <b>B</b>
        </el-button>
        <el-button size="small" @click="execCommand('italic')" title="斜体">
          <i>I</i>
        </el-button>
        <el-button size="small" @click="execCommand('underline')" title="下划线">
          <u>U</u>
        </el-button>
      </el-button-group>

      <el-button-group>
        <el-button size="small" @click="execCommand('insertOrderedList')" title="有序列表">
          1.
        </el-button>
        <el-button size="small" @click="execCommand('insertUnorderedList')" title="无序列表">
          •
        </el-button>
      </el-button-group>

      <el-button-group>
        <el-button size="small" @click="execCommand('formatBlock', 'H3')" title="标题">
          H3
        </el-button>
        <el-button size="small" @click="execCommand('formatBlock', 'P')" title="段落">
          P
        </el-button>
      </el-button-group>
    </div>

    <!-- 编辑区域 -->
    <div
        ref="editorRef"
        class="editor-content"
        contenteditable="true"
        @input="handleInput"
        @paste="handlePaste"
        v-html="modelValue"
        :placeholder="placeholder"
    ></div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

// ✅ 注意：这里没有任何图标导入！

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  showToolbar: {
    type: Boolean,
    default: true
  },
  placeholder: {
    type: String,
    default: '请输入内容...'
  }
})

const emit = defineEmits(['update:modelValue'])

const editorRef = ref(null)

const execCommand = (command, value = null) => {
  document.execCommand(command, false, value)
  editorRef.value?.focus()
  handleInput()
}

const handleInput = () => {
  const content = editorRef.value?.innerHTML || ''
  emit('update:modelValue', content)
}

const handlePaste = (e) => {
  e.preventDefault()
  const text = e.clipboardData.getData('text/plain')
  document.execCommand('insertText', false, text)
}

watch(() => props.modelValue, (newVal) => {
  if (editorRef.value && editorRef.value.innerHTML !== newVal) {
    editorRef.value.innerHTML = newVal
  }
})
</script>

<style scoped>
.rich-editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.editor-toolbar {
  padding: 8px;
  background: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.editor-toolbar .el-button {
  min-width: 40px;
  font-weight: bold;
}

.editor-toolbar b {
  font-weight: 900;
  font-style: normal;
}

.editor-toolbar i {
  font-style: italic;
  font-weight: normal;
}

.editor-toolbar u {
  text-decoration: underline;
  font-weight: normal;
  font-style: normal;
}

.editor-content {
  min-height: 300px;
  padding: 12px;
  outline: none;
  font-size: 14px;
  line-height: 1.8;
  overflow-y: auto;
}

.editor-content:empty:before {
  content: attr(placeholder);
  color: #c0c4cc;
}

.editor-content:focus {
  background: #fff;
}

:deep(.editor-content) {
  p { margin: 10px 0; }
  ul, ol { padding-left: 20px; margin: 10px 0; }
  blockquote {
    border-left: 4px solid #409eff;
    padding-left: 15px;
    margin: 10px 0;
    color: #666;
    background: #f5f7fa;
    padding: 10px 15px;
  }
  img { max-width: 100%; height: auto; }
  h1, h2, h3 { margin: 15px 0 10px; font-weight: bold; }
}
</style>
