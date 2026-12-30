// app.js
// 引入封装好的网络请求工具
const fetch = require('./utils/fetch.js')

App({
  onLaunch: function () {
    // 小程序启动时，检查是否已经登录
    this.checkLogin()
  },

  // 检查是否已经微信登录
  checkLogin: function () {
    fetch('/user/checkLogin').then((res) => {
      if (res.isLogin) {
        console.log('已登录')
        this.globalData.isLogin = true
        this.loginDone()
      } else {
        console.log('未登录')
        // 未登录，执行登录
        this.login()
      }
    }).catch((err) => {
      console.log('检查登录状态失败', err)
    })
  },

  // 微信登录
  login: function () {
    // 通过 wx.login 获取临时登录凭证 code
    wx.login({
      success: (res) => {
        // 将 js_code 发送给后端，换取 openid 并完成登录
        fetch('/user/login?js_code=' + res.code).then((res) => {
          if (res.isLogin) {
            console.log('已登录')
            this.globalData.isLogin = true
            this.loginDone()
          } else {
            console.log('登录失败：', res.message)
          }
        }).catch((err) => {
          console.log('登录失败', err)
        })
      }
    })
  },

  // 登录完成后：标记状态，并通知等待登录完成的页面
  loginDone: function () {
    this.globalData.loginReady = true
    if (typeof this.loginReadyCallback === 'function') {
      this.loginReadyCallback()
      this.loginReadyCallback = null
    }
  },

  // ================= 全局购物车 =================
  // 购物车数据保存在 globalData.cart 中，格式 { 菜品id: 数量 }
  // 菜单页、搜索页、收藏页都读写同一份数据，避免每个页面各存一份
  addToCart: function (foodId, number) {
    const cart = this.globalData.cart || (this.globalData.cart = {})
    cart[foodId] = (cart[foodId] || 0) + (number || 1)
    return cart
  },

  getCartCount: function () {
    const cart = this.globalData.cart || {}
    let count = 0
    for (const key in cart) {
      count += cart[key]
    }
    return count
  },

  clearCart: function () {
    this.globalData.cart = {}
  },

  // 全局共享数据
  globalData: {
    isLogin: false,
    loginReady: false,
    // 全局购物车：{ 菜品id: 数量 }
    cart: {}
  }
})
