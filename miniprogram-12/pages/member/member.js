// pages/member/member.js
// 会员中心：积分卡片、积分明细（分页）、积分兑换优惠券、我的优惠券
const fetch = require('../../utils/fetch.js')
const app = getApp()

Page({
  data: {
    isLogin: true,
    // 会员信息：points 当前积分、total_points 累计获得、coupon_count 可用券数
    info: { points: 0, total_points: 0, coupon_count: 0 },
    activeTab: 0,
    // 积分明细
    records: [],
    recordPage: 1,
    recordHasMore: false,
    loadingRecord: false,
    // 可兑换优惠券、我的优惠券
    coupons: [],
    myCoupons: [],
    exchanging: false
  },

  onShow: function () {
    this.setData({ isLogin: app.globalData.isLogin })
    if (!app.globalData.loginReady) {
      app.loginReadyCallback = () => this.onShow()
      return
    }
    if (app.globalData.isLogin) {
      this.refreshAll()
    }
  },

  // 刷新积分信息和当前标签页的数据
  refreshAll: function () {
    this.loadInfo()
    if (this.data.activeTab === 0) {
      this.loadRecords(1)
    } else if (this.data.activeTab === 1) {
      this.loadCoupons()
    } else {
      this.loadMyCoupons()
    }
  },

  // 加载会员信息
  loadInfo: function () {
    fetch('/member/info').then((res) => {
      if (res && res.id) {
        this.setData({ info: res })
      }
    }).catch((err) => {
      console.log('加载会员信息失败', err)
    })
  },

  // 切换标签页
  switchTab: function (e) {
    const tab = Number(e.currentTarget.dataset.tab)
    if (tab === this.data.activeTab) return
    this.setData({ activeTab: tab })
    if (tab === 0) {
      this.loadRecords(1)
    } else if (tab === 1) {
      this.loadCoupons()
    } else {
      this.loadMyCoupons()
    }
  },

  // 加载积分流水（page 从 1 开始）
  loadRecords: function (page) {
    if (this.data.loadingRecord) return
    this.setData({ loadingRecord: true })
    fetch('/member/records', { page: page }, 'get').then((res) => {
      const list = (res && res.list) || []
      const records = page === 1 ? list : this.data.records.concat(list)
      this.setData({
        records: records,
        recordPage: page,
        recordHasMore: !!(res && res.has_more),
        loadingRecord: false
      })
    }).catch((err) => {
      console.log('加载积分明细失败', err)
      this.setData({ loadingRecord: false })
    })
  },

  // 上拉触底加载更多积分明细
  onReachBottom: function () {
    if (this.data.isLogin && this.data.activeTab === 0 && this.data.recordHasMore && !this.data.loadingRecord) {
      this.loadRecords(this.data.recordPage + 1)
    }
  },

  // 加载可兑换的优惠券
  loadCoupons: function () {
    fetch('/member/coupons').then((res) => {
      if (Array.isArray(res)) this.setData({ coupons: res })
    }).catch((err) => {
      console.log('加载优惠券失败', err)
    })
  },

  // 加载我的优惠券
  loadMyCoupons: function () {
    fetch('/member/myCoupons').then((res) => {
      if (Array.isArray(res)) this.setData({ myCoupons: res })
    }).catch((err) => {
      console.log('加载我的优惠券失败', err)
    })
  },

  // 点击兑换按钮：二次确认后调用兑换接口
  exchange: function (e) {
    const dataset = e.currentTarget.dataset
    const cost = Number(dataset.cost)
    const currentPoints = this.data.info.points || 0
    if (currentPoints < cost) {
      wx.showToast({ title: '积分不足，还差 ' + (cost - currentPoints) + ' 积分', icon: 'none' })
      return
    }
    if (this.data.exchanging) return
    wx.showModal({
      title: '积分兑换',
      content: '确定消耗 ' + cost + ' 积分兑换「' + dataset.name + '」吗？',
      success: (r) => {
        if (!r.confirm) return
        this.setData({ exchanging: true })
        fetch('/member/exchange', { couponId: Number(dataset.id) }).then((res) => {
          this.setData({ exchanging: false })
          if (res && res.success) {
            wx.showToast({ title: '兑换成功', icon: 'success' })
            // 兑换成功后刷新积分、按钮状态，必要时刷新流水
            this.loadInfo()
            this.loadCoupons()
            if (this.data.activeTab === 0) this.loadRecords(1)
          } else {
            wx.showToast({ title: (res && res.message) || '兑换失败', icon: 'none' })
          }
        }).catch((err) => {
          console.log('兑换失败', err)
          this.setData({ exchanging: false })
          wx.showToast({ title: '兑换失败，请检查网络', icon: 'none' })
        })
      }
    })
  },

  // 未登录时去“我的”页登录
  goLogin: function () {
    wx.switchTab({ url: '/pages/user/user' })
  }
})
