// pages/order/order.js
// 订单列表页：状态筛选、分页加载、取消待支付订单、待支付订单可支付（可使用优惠券）
const fetch = require('../../utils/fetch.js')
const pay = require('../../utils/pay.js')
const app = getApp()

// 每页订单数量
const PAGE_SIZE = 10

Page({
  data: {
    // 状态筛选标签：value 为 -1 表示全部
    statusTabs: [
      { label: '全部', value: -1 },
      { label: '待支付', value: 0 },
      { label: '已支付', value: 1 },
      { label: '已取消', value: 3 }
    ],
    currentStatus: -1,
    orders: [],
    lastId: 0,
    hasMore: false,
    loading: false,
    isLogin: true,
    // 支付时选择优惠券的弹层状态
    paying: false,
    showCoupon: false,
    coupons: [],
    payPrice: 0
  },

  onShow: function () {
    this.setData({ isLogin: app.globalData.isLogin })
    if (!app.globalData.loginReady) {
      app.loginReadyCallback = () => this.onShow()
      return
    }
    if (app.globalData.isLogin) {
      this.refresh()
    } else {
      this.setData({ orders: [], lastId: 0, hasMore: false })
    }
  },

  // 重新加载第一页
  refresh: function () {
    this.setData({ orders: [], lastId: 0, hasMore: false })
    this.loadOrders(0)
  },

  // 切换状态标签
  changeStatus: function (e) {
    const status = Number(e.currentTarget.dataset.status)
    if (status === this.data.currentStatus) return
    this.setData({ currentStatus: status })
    this.refresh()
  },

  // 加载订单，lastId 为 0 表示第一页，否则加载更早的订单
  loadOrders: function (lastId) {
    if (this.data.loading) return
    this.setData({ loading: true })
    const params = { last_id: lastId || 0, row: PAGE_SIZE }
    if (this.data.currentStatus >= 0) {
      params.status = this.data.currentStatus
    }
    fetch('/food/orderlist', params, 'get').then((res) => {
      const list = (res && res.list) || []
      const orders = lastId > 0 ? this.data.orders.concat(list) : list
      this.setData({
        orders: orders,
        lastId: (res && res.last_id) || 0,
        hasMore: list.length === PAGE_SIZE,
        loading: false
      })
    }).catch((err) => {
      console.log('加载订单失败', err)
      this.setData({ loading: false })
      wx.showToast({ title: '加载订单失败', icon: 'none' })
    })
  },

  // 上拉触底加载下一页
  onReachBottom: function () {
    if (this.data.isLogin && this.data.hasMore && !this.data.loading) {
      this.loadOrders(this.data.lastId)
    }
  },

  // 进入订单详情
  goDetail: function (e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/detail/detail?id=' + id })
  },

  // 支付订单（catchtap 阻止冒泡，不会跳转详情）：先查可用优惠券，再决定弹选券弹层还是直接确认支付
  payOrder: function (e) {
    const id = Number(e.currentTarget.dataset.id)
    this.payOrderId = id
    pay.startPay(this, id, () => {
      // 支付成功后清空本地购物车，刷新列表（状态变为已支付）
      app.clearCart()
      this.refresh()
    })
  },

  // 关闭优惠券弹层
  closeCoupon: function () {
    pay.closeCoupon(this)
  },

  // 优惠券弹层点“确认支付”
  confirmPay: function (e) {
    pay.confirmCoupon(this, this.payOrderId, e, () => {
      app.clearCart()
      this.refresh()
    })
  },

  // 取消订单（catchtap 阻止冒泡，不会跳转详情）
  cancelOrder: function (e) {
    const id = Number(e.currentTarget.dataset.id)
    wx.showModal({
      title: '取消订单',
      content: '确定取消这笔订单吗？取消后无法恢复。',
      confirmText: '确定',
      confirmColor: '#ff4d4f',
      success: (r) => {
        if (!r.confirm) return
        fetch('/food/cancelOrder', { id: id }).then((res) => {
          wx.showToast({ title: (res && res.message) || '操作失败', icon: 'none' })
          if (res && res.success) {
            // 取消后清空本地购物车，菜单页 onShow 时会同步数量为 0
            app.clearCart()
            this.refresh()
          }
        }).catch((err) => {
          console.log('取消订单失败', err)
          wx.showToast({ title: '取消失败，请检查网络', icon: 'none' })
        })
      }
    })
  },

  // 未登录时去“我的”页登录
  goLogin: function () {
    wx.switchTab({ url: '/pages/user/user' })
  }
})
