// pages/checkout/checkout.js
// 订单确认页：展示订单详情、添加备注、支付（可选择优惠券抵扣）
const fetch = require('../../utils/fetch.js')
const pay = require('../../utils/pay.js')

Page({
  data: {
    order: {},
    comment: '',
    // 支付时选择优惠券的弹层状态
    paying: false,
    showCoupon: false,
    coupons: [],
    payPrice: 0
  },

  onLoad: function (options) {
    this.orderId = Number(options.id)
    this.loadOrder()
  },

  // 获取订单详情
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

  onComment: function (e) {
    this.setData({ comment: e.detail.value })
  },

  // 添加备注
  commentOrder: function () {
    fetch('/food/commentOrder', { id: this.orderId, comment: this.data.comment }).then((res) => {
      wx.showToast({ title: res.message || '备注成功', icon: 'none' })
      this.loadOrder()
    })
  },

  // 支付：先查可用优惠券，有券弹出选择弹层，没券直接确认原价支付
  pay: function () {
    pay.startPay(this, this.orderId, () => {
      setTimeout(() => {
        wx.switchTab({ url: '/pages/order/order' })
      }, 800)
    })
  },

  // 关闭优惠券弹层
  closeCoupon: function () {
    pay.closeCoupon(this)
  },

  // 优惠券弹层点“确认支付”
  confirmPay: function (e) {
    pay.confirmCoupon(this, this.orderId, e, () => {
      setTimeout(() => {
        wx.switchTab({ url: '/pages/order/order' })
      }, 800)
    })
  }
})
