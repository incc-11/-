// pages/detail/detail.js
// 订单详情页：查看订单状态和菜品明细，待支付订单可支付（可使用优惠券）或取消
const fetch = require('../../utils/fetch.js')
const pay = require('../../utils/pay.js')
const app = getApp()

Page({
  data: {
    order: {},
    paying: false,
    // 支付时选择优惠券的弹层状态
    showCoupon: false,
    coupons: [],
    payPrice: 0
  },

  onLoad: function (options) {
    this.orderId = Number(options.id)
    this.loadOrder()
  },

  loadOrder: function () {
    fetch('/food/getOrderById', { id: this.orderId }, 'post').then((res) => {
      if (!res || !res.id) {
        wx.showToast({ title: '订单不存在', icon: 'none' })
        return
      }
      this.setData({ order: res })
    }).catch((err) => {
      console.log('获取订单失败', err)
    })
  },

  // 支付订单：先查有没有可用的优惠券，有券弹出选择弹层，没券直接确认支付原价
  payOrder: function () {
    pay.startPay(this, this.orderId, () => {
      // 支付成功后清空购物车，并重新加载订单（状态变为已支付，按钮自动消失）
      app.clearCart()
      this.loadOrder()
    })
  },

  // 关闭优惠券弹层
  closeCoupon: function () {
    pay.closeCoupon(this)
  },

  // 优惠券弹层点“确认支付”
  confirmPay: function (e) {
    pay.confirmCoupon(this, this.orderId, e, () => {
      app.clearCart()
      this.loadOrder()
    })
  },

  // 取消订单（只有待支付订单显示按钮）
  cancelOrder: function () {
    wx.showModal({
      title: '取消订单',
      content: '确定取消这笔订单吗？取消后无法恢复。',
      confirmText: '确定',
      confirmColor: '#ff4d4f',
      success: (r) => {
        if (!r.confirm) return
        fetch('/food/cancelOrder', { id: this.orderId }).then((res) => {
          wx.showToast({ title: (res && res.message) || '操作失败', icon: 'none' })
          if (res && res.success) {
            // 取消后清空本地购物车，并重新加载订单详情
            app.clearCart()
            this.loadOrder()
          }
        }).catch((err) => {
          console.log('取消订单失败', err)
          wx.showToast({ title: '取消失败，请检查网络', icon: 'none' })
        })
      }
    })
  }
})
