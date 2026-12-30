// utils/pay.js
// 支付公共逻辑：详情页、订单列表页、结算页都用同一套“查可用券 → 选券 → 支付”的流程
const fetch = require('./fetch.js')

/**
 * 查询订单支付信息：订单应付金额 + 用户未使用的优惠券（带是否可用标记）
 * @param {number} orderId 订单 id
 */
function loadPayInfo(orderId) {
  return fetch('/food/payInfo', { orderId: orderId }, 'get')
}

/**
 * 提交支付
 * @param {number} orderId      订单 id
 * @param {number} userCouponId 选用的用户优惠券 id，0 表示不使用优惠券
 */
function submitPay(orderId, userCouponId) {
  const data = { id: orderId }
  if (userCouponId && userCouponId > 0) {
    data.userCouponId = userCouponId
  }
  return fetch('/food/pay', data)
}

/**
 * 支付入口（由页面的“立即支付/支付”按钮调用）：
 * 1. 先请求 /food/payInfo，拿到用户手上未使用的优惠券
 * 2. 没有优惠券：直接弹系统确认框，按原价支付
 * 3. 有优惠券：打开 coupon-picker 组件让用户选券（含不可用券的置灰提示），
 *    用户点“确认支付”后由组件抛 confirm 事件，页面再调 confirmCoupon()
 * @param {object}   page     当前页面实例（this）
 * @param {number}   orderId  订单 id
 * @param {function} onSuccess 支付成功后的回调（刷新订单等）
 */
function startPay(page, orderId, onSuccess) {
  if (page.data.paying) return
  loadPayInfo(orderId).then((res) => {
    if (!res || !res.order_id) {
      wx.showToast({ title: '订单不存在', icon: 'none' })
      return
    }
    const coupons = res.coupons || []
    if (coupons.length === 0) {
      // 没有优惠券，沿用原来的确认弹窗
      wx.showModal({
        title: '确认支付',
        content: '确认支付 ￥' + res.price + ' 吗？',
        confirmText: '支付',
        confirmColor: '#ff8c00',
        success: (r) => {
          if (r.confirm) doSubmit(page, orderId, 0, onSuccess)
        }
      })
    } else {
      // 打开优惠券选择弹层，由组件的 observers 自动默认选中面额最大的可用券
      page.setData({
        showCoupon: true,
        coupons: coupons,
        payPrice: res.price
      })
    }
  }).catch((err) => {
    console.log('获取支付信息失败', err)
    wx.showToast({ title: '获取订单信息失败，请检查网络', icon: 'none' })
  })
}

/**
 * 真正调用 /food/pay 提交支付
 */
function doSubmit(page, orderId, userCouponId, onSuccess) {
  if (page.data.paying) return
  page.setData({ paying: true })
  wx.showLoading({ title: '支付中...' })
  submitPay(orderId, userCouponId).then((res) => {
    wx.hideLoading()
    page.setData({ paying: false, showCoupon: false })
    wx.showToast({
      title: (res && res.message) || '支付成功',
      icon: (res && res.success) ? 'success' : 'none'
    })
    if (res && res.success && typeof onSuccess === 'function') {
      onSuccess(res)
    }
  }).catch((err) => {
    wx.hideLoading()
    page.setData({ paying: false })
    console.log('支付失败', err)
    wx.showToast({ title: '支付失败，请检查网络', icon: 'none' })
  })
}

/** 关闭优惠券弹层（支付中不允许关闭） */
function closeCoupon(page) {
  if (page.data.paying) return
  page.setData({ showCoupon: false })
}

/**
 * 优惠券弹层点“确认支付”后的处理
 * @param {object} e 组件 confirm 事件，e.detail.couponId 为选中的券 id（0 表示不用券）
 */
function confirmCoupon(page, orderId, e, onSuccess) {
  const couponId = (e && e.detail && e.detail.couponId) || 0
  doSubmit(page, orderId, couponId, onSuccess)
}

module.exports = {
  startPay: startPay,
  closeCoupon: closeCoupon,
  confirmCoupon: confirmCoupon
}
