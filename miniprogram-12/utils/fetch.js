// utils/fetch.js
// 封装 http 请求：使用 Promise 将异步操作以同步操作的流程表达出来，
// 避免层层嵌套的回调函数
const config = require('./config.js')
const decodeCookie = require('./decodeCookie.js')

// 保存服务端返回的 sessionId，用于保持登录状态
let sessionId = ''

/**
 * 封装 wx.request 请求
 * @param {string} url    接口地址（相对路径，如 /user/login）
 * @param {object} data   请求参数（GET 请求可省略）
 * @param {string} method 可选，请求方法（如 'post'）；不传时自动判断（有 data 为 POST）
 * @returns {Promise} 返回 Promise，resolve 值为服务端返回的数据
 */
function fetch(url, data, method) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: config.host + url,
      data: data || {},
      method: (method || (data ? 'POST' : 'GET')).toUpperCase(),
      header: {
        'content-type': 'application/json',
        'cookie': 'JSESSIONID=' + sessionId
      },
      success: function (res) {
        // 服务端通过 Set-Cookie 返回 sessionId，保存下来，
        // 后续请求携带该 cookie，保持登录状态
        if (res.header && res.header['Set-Cookie']) {
          const cookie = decodeCookie(res.header['Set-Cookie'])
          if (cookie.JSESSIONID) {
            sessionId = cookie.JSESSIONID
          }
        }
        resolve(res.data)
      },
      fail: function (err) {
        reject(err)
      }
    })
  })
}

/**
 * 封装 wx.uploadFile 文件上传请求（头像上传使用）
 * 与 fetch 共用同一个 sessionId，保证上传请求也处于登录状态
 * @param {string} url      接口地址（相对路径，如 /user/uploadAvatar）
 * @param {string} filePath 本地临时文件路径（chooseAvatar 返回的路径）
 * @param {string} name     后端接收文件的参数名，默认 file
 * @returns {Promise} resolve 值为后端返回的 JSON 对象
 */
fetch.upload = function (url, filePath, name) {
  return new Promise((resolve, reject) => {
    wx.uploadFile({
      url: config.host + url,
      filePath: filePath,
      name: name || 'file',
      header: {
        'cookie': 'JSESSIONID=' + sessionId
      },
      success: function (res) {
        // 上传接口同样可能返回 Set-Cookie
        if (res.header && res.header['Set-Cookie']) {
          const cookie = decodeCookie(res.header['Set-Cookie'])
          if (cookie.JSESSIONID) {
            sessionId = cookie.JSESSIONID
          }
        }
        let data = res.data
        try {
          data = JSON.parse(res.data)
        } catch (e) {
          // 后端返回的不是 JSON 时保持原样
        }
        resolve(data)
      },
      fail: function (err) {
        reject(err)
      }
    })
  })
}

module.exports = fetch
