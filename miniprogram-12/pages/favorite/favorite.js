// pages/favorite/favorite.js
// 我的收藏页：展示当前登录用户收藏的菜品，支持取消收藏、加入购物车
const fetch = require('../../utils/fetch.js')
const app = getApp()

Page({
  data: {
    list: [],
    total: 0,
    isLogin: true,
    cartCount: 0
  },

  onShow: function () {
    this.setData({
      isLogin: app.globalData.isLogin,
      cartCount: app.getCartCount()
    })
    if (!app.globalData.loginReady) {
      app.loginReadyCallback = () => this.onShow()
      return
    }
    if (app.globalData.isLogin) {
      this.loadList()
    } else {
      this.setData({ list: [], total: 0 })
    }
  },

  // 加载收藏列表
  loadList: function () {
    fetch('/favorite/list').then((res) => {
      const list = (res && res.list) || []
      this.setData({
        list: list,
        total: (res && res.total) || list.length
      })
    }).catch((err) => {
      console.log('加载收藏失败', err)
      wx.showToast({ title: '加载收藏失败', icon: 'none' })
    })
  },

  // 收藏按钮状态变化：取消收藏时把该菜品从列表移除
  onFavoriteChange: function (e) {
    if (e.detail.isFavorite) return
    const list = this.data.list.filter((item) => item.id !== e.detail.foodId)
    this.setData({ list: list, total: list.length })
  },

  // 加入购物车
  addToCart: function (e) {
    const id = Number(e.currentTarget.dataset.id)
    app.addToCart(id, 1)
    this.setData({ cartCount: app.getCartCount() })
    wx.showToast({ title: '已加入购物车', icon: 'none' })
  },

  // 点击菜品进入菜单页对应分类并定位到该菜品
  goFood: function (e) {
    const dataset = e.currentTarget.dataset
    wx.navigateTo({
      url: '/pages/list/list?categoryId=' + dataset.categoryId + '&foodId=' + dataset.id
    })
  },

  // 去菜单页：页面栈中已有菜单页则返回，否则打开
  goToList: function () {
    const pages = getCurrentPages()
    let index = -1
    for (let i = pages.length - 1; i >= 0; i--) {
      if (pages[i].route === 'pages/list/list') {
        index = i
        break
      }
    }
    if (index >= 0) {
      wx.navigateBack({ delta: pages.length - 1 - index })
    } else {
      wx.navigateTo({ url: '/pages/list/list' })
    }
  },

  // 未登录时去“我的”页登录
  goLogin: function () {
    wx.switchTab({ url: '/pages/user/user' })
  }
})
