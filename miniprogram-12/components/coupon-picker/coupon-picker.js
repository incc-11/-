// components/coupon-picker/coupon-picker.js
// 支付时选择优惠券的底部弹层组件（自定义组件：properties 接收父页面数据，triggerEvent 向父页面抛事件）
// 使用方式：
// <coupon-picker show="{{showCoupon}}" price="{{payPrice}}" coupons="{{coupons}}" paying="{{paying}}"
//   bind:close="closeCoupon" bind:confirm="confirmPay" />
Component({
  properties: {
    // 是否显示弹层
    show: {
      type: Boolean,
      value: false
    },
    // 订单当前应付金额
    price: {
      type: Number,
      value: 0
    },
    // 可用优惠券列表（/food/payInfo 返回的 coupons，带 usable 标记）
    coupons: {
      type: Array,
      value: []
    },
    // 父页面是否正在支付中（支付中禁用按钮）
    paying: {
      type: Boolean,
      value: false
    }
  },

  data: {
    // 当前选中的优惠券 id，0 表示不使用优惠券
    selectedId: 0,
    // 本次抵扣金额
    discount: 0,
    // 实付金额
    payPrice: 0
  },

  observers: {
    // 弹层打开或优惠券/订单金额变化时，默认选中面额最大的可用券
    'show, price, coupons': function (show, price, coupons) {
      if (!show) return
      let selectedId = 0
      let best = 0
      ;(coupons || []).forEach((c) => {
        if (c.usable && c.discount_amount > best) {
          best = c.discount_amount
          selectedId = c.id
        }
      })
      this.recalc(selectedId, coupons, price)
    }
  },

  methods: {
    // 根据选中的券重新计算抵扣金额和实付金额
    recalc: function (selectedId, coupons, price) {
      const list = coupons || this.data.coupons || []
      const p = Number(price || 0)
      let discount = 0
      if (selectedId > 0) {
        const selected = list.find((c) => c.id === selectedId)
        if (selected && selected.usable) {
          discount = Math.min(Number(selected.discount_amount || 0), p)
        }
      }
      discount = Math.round(discount * 100) / 100
      const payPrice = Math.max(0, Math.round((p - discount) * 100) / 100)
      this.setData({
        selectedId: selectedId,
        discount: discount,
        payPrice: payPrice
      })
    },

    // 点击某张券 / 不使用优惠券
    choose: function (e) {
      if (this.data.paying) return
      const dataset = e.currentTarget.dataset
      const id = Number(dataset.id)
      if (id > 0 && !dataset.usable) {
        wx.showToast({
          title: dataset.reason ? '该券' + dataset.reason : '订单金额未满足使用门槛',
          icon: 'none'
        })
        return
      }
      this.recalc(id, this.data.coupons, this.data.price)
    },

    // 关闭弹层
    close: function () {
      if (this.data.paying) return
      this.triggerEvent('close')
    },

    // 确认支付：把选中的券 id 抛给父页面
    confirm: function () {
      if (this.data.paying) return
      this.triggerEvent('confirm', {
        couponId: this.data.selectedId,
        discount: this.data.discount,
        payPrice: this.data.payPrice
      })
    },

    // 阻止点击面板内容时冒泡到遮罩关闭弹层
    stop: function () {}
  }
})
