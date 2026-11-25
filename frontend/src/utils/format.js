import dayjs from 'dayjs'

/**
 * 全局时间格式化 - 统一处理所有时间格式
 * @param {*} val 时间(字符串/Date/时间戳)
 * @param {string} fmt 格式
 */
export function formatTime(val, fmt = 'YYYY-MM-DD HH:mm:ss') {
  if (!val) return '-'
  const d = dayjs(val)
  if (!d.isValid()) return val
  return d.format(fmt)
}

export function formatDate(val) {
  return formatTime(val, 'YYYY-MM-DD')
}
