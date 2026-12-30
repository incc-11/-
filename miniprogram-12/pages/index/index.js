// pages/index/index.js
// 商家首页：加载页面时向后端请求主页需要的数据
const fetch = require('../../utils/fetch.js')
const app = getApp()

Page({
  data: {
    statusBarHeight: 20,
    img_swiper: [],
    img_category: [],
    img_ad: ''
  },

  onLoad: function () {
    // 获取状态栏高度，用于自定义导航栏
    const sys = wx.getWindowInfo ? wx.getWindowInfo() : wx.getSystemInfoSync()
    this.setData({
      statusBarHeight: sys.statusBarHeight || 20
    })

    // 登录完成后才能请求主页数据（后端 index 接口需要已登录）
    if (app.globalData.loginReady) {
      this.loadData()
    } else {
      app.loginReadyCallback = () => this.loadData()
    }
  },

  // 加载主页数据
  loadData: function () {
    fetch('/food/index').then((res) => {
      this.setData({
        img_swiper: res.img_swiper || [],
        img_category: res.img_category || [],
        img_ad: res.img_ad || ''
      })
    }).catch((err) => {
      console.log('加载主页数据失败', err)
    })
  },

  // 开启点餐之旅：进入菜单列表页
  goToList: function () {
    wx.navigateTo({
      url: '/pages/list/list'
    })
  },

  // 进入搜索页
  goSearch: function () {
    wx.navigateTo({
      url: '/pages/search/search'
    })
  }
})
