// pages/list/list.js
// 菜单列表页：菜品类别和菜品展示 + 购物车 + 收藏
const fetch = require('../../utils/fetch.js')
const app = getApp()

Page({
  data: {
    categories: [],
    currentIndex: 0,
    currentFoods: [],
    promotion: [],
    cartCount: 0,
    cartPrice: '0.00',
    // 从搜索页/收藏页跳转过来时，滚动到指定菜品
    scrollIntoView: ''
  },

  onLoad: function (options) {
    // 保存页面参数：categoryId 要定位的分类，foodId 要滚动到的菜品
    this.options = options || {}
    if (app.globalData.loginReady) {
      this.loadData()
    } else {
      app.loginReadyCallback = () => this.loadData()
    }
  },

  // 每次显示页面时，把全局购物车的数量同步到菜品上
  // 这样在搜索页、收藏页加购，或者取消订单清空购物车后，菜单页显示都是最新的
  onShow: function () {
    if (this.data.categories.length > 0) {
      this.syncCart()
    }
  },

  // 加载菜单数据
  loadData: function () {
    fetch('/food/list').then((res) => {
      const categories = res.list || []
      const cart = app.globalData.cart || {}
      // 给每个菜品附加购物车数量和收藏状态
      categories.forEach((cat) => {
        (cat.food || []).forEach((f) => {
          f.number = cart[f.id] || 0
          if (f.is_favorite === undefined) f.is_favorite = false
        })
      })
      this.setData({
        categories: categories,
        promotion: res.promotion || []
      })

      // 默认选中第一个分类；如果带了 categoryId 则选中对应分类
      let index = 0
      const categoryId = Number(this.options.categoryId)
      if (categoryId) {
        for (let i = 0; i < categories.length; i++) {
          if (categories[i].id === categoryId) {
            index = i
            break
          }
        }
      }
      this.selectCategory(index)
      this.updateCart()

      // 带了 foodId 时，等列表渲染完后滚动到该菜品
      const foodId = this.options.foodId
      if (foodId) {
        setTimeout(() => {
          this.setData({ scrollIntoView: 'food-' + foodId })
        }, 300)
      }
    }).catch((err) => {
      console.log('加载菜单失败', err)
    })
  },

  // 把全局购物车同步到当前页面数据
  syncCart: function () {
    const cart = app.globalData.cart || {}
    const categories = this.data.categories
    categories.forEach((cat) => {
      (cat.food || []).forEach((f) => {
        f.number = cart[f.id] || 0
      })
    })
    this.setData({ categories: categories })
    this.selectCategory(this.data.currentIndex)
    this.updateCart()
  },

  // 选择左侧分类
  selectCategory: function (e) {
    const index = (typeof e === 'number') ? e : e.currentTarget.dataset.index
    const foods = this.data.categories[index] ? this.data.categories[index].food : []
    this.setData({
      currentIndex: index,
      currentFoods: foods
    })
  },

  // 修改某个菜品的数量（delta 为 1 或 -1）
  changeNumber: function (id, delta) {
    const categories = this.data.categories
    let target = null
    categories.forEach((cat) => {
      (cat.food || []).forEach((f) => {
        if (f.id === id) target = f
      })
    })
    if (!target) return
    const next = (target.number || 0) + delta
    if (next < 0) return
    target.number = next
    this.setData({ categories: categories })
    // 重新把分类下的菜品赋给 currentFoods，保证右侧列表刷新
    this.selectCategory(this.data.currentIndex)
    this.updateCart()
  },

  // 加一件
  add: function (e) {
    this.changeNumber(Number(e.currentTarget.dataset.id), 1)
  },

  // 减一件
  minus: function (e) {
    this.changeNumber(Number(e.currentTarget.dataset.id), -1)
  },

  // 更新购物车统计，同时写回全局购物车
  updateCart: function () {
    let count = 0
    let price = 0
    const cart = {}
    this.data.categories.forEach((cat) => {
      (cat.food || []).forEach((f) => {
        if (f.number > 0) {
          count += f.number
          price += f.number * f.price
          cart[f.id] = f.number
        }
      })
    })
    app.globalData.cart = cart
    this.setData({
      cartCount: count,
      cartPrice: price.toFixed(2)
    })
  },

  // 收藏状态变化（自定义组件 triggerEvent 触发）
  onFavoriteChange: function (e) {
    const detail = e.detail
    const categories = this.data.categories
    categories.forEach((cat) => {
      (cat.food || []).forEach((f) => {
        if (f.id === detail.foodId) {
          f.is_favorite = detail.isFavorite
        }
      })
    })
    this.setData({ categories: categories })
    this.selectCategory(this.data.currentIndex)
  },

  // 进入搜索页
  goSearch: function () {
    wx.navigateTo({ url: '/pages/search/search' })
  },

  // 下单
  createOrder: function () {
    const order = []
    this.data.categories.forEach((cat) => {
      (cat.food || []).forEach((f) => {
        if (f.number > 0) {
          order.push({ id: f.id, number: f.number, price: f.price })
        }
      })
    })

    if (order.length === 0) {
      wx.showToast({ title: '请先选择菜品', icon: 'none' })
      return
    }

    fetch('/food/createOrder', { order: order }).then((res) => {
      if (res.order_id) {
        this.clearCart()
        // 下单成功，跳转到订单确认页
        wx.navigateTo({ url: '/pages/checkout/checkout?id=' + res.order_id })
      } else {
        wx.showToast({ title: res.message || '下单失败', icon: 'none' })
      }
    }).catch((err) => {
      console.log('下单失败', err)
      wx.showToast({ title: '下单失败', icon: 'none' })
    })
  },

  // 清空购物车（下单成功后调用）
  clearCart: function () {
    const categories = this.data.categories
    categories.forEach((cat) => {
      (cat.food || []).forEach((f) => {
        f.number = 0
      })
    })
    app.clearCart()
    this.setData({ categories: categories })
    this.selectCategory(this.data.currentIndex)
    this.updateCart()
  }
})
