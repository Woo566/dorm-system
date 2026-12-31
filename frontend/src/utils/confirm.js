/**
 * 通用删除确认弹窗
 * 用居中的 Modal.confirm 替代原先贴在按钮旁的小气泡（a-popconfirm），
 * 按钮文案为中文，确认按钮为危险色，确认期间自动显示 loading。
 */
import { h } from 'vue'
import { Modal } from 'ant-design-vue'
import { ExclamationCircleFilled } from '@ant-design/icons-vue'

/**
 * @param {Object} options
 * @param {string} [options.title]   弹窗标题，如「删除学生」
 * @param {string} [options.content] 提示正文，说明删除对象与后果
 * @param {Function} options.onOk    点击「确定删除」后执行的删除逻辑（可返回 Promise）
 */
export function showDeleteConfirm({
  title = '删除确认',
  content = '确定要删除这条数据吗？删除后不可恢复。',
  onOk
} = {}) {
  return Modal.confirm({
    title,
    content,
    icon: h(ExclamationCircleFilled, { style: { color: '#ff4d4f' } }),
    centered: true,
    width: 440,
    okText: '确定删除',
    okType: 'danger',
    cancelText: '取消',
    maskClosable: true,
    onOk
  })
}
