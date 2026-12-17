const IMAGE_VERSION = '20261216'

export function withImageVersion(url) {
  if (!url) return ''
  const separator = url.includes('?') ? '&' : '?'
  return `${url}${separator}v=${IMAGE_VERSION}`
}
