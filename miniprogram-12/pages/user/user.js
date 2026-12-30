// pages/user/user.js
// 我的页面：头像上传、昵称保存、积分展示、功能入口、消费记录、退出登录
const fetch = require('../../utils/fetch.js')
const app = getApp()

Page({
  data: {
    isLogin: false,
    // 头像相对路径（存数据库，保存昵称时一起提交）
    avatar: '',
    // 头像完整地址（页面显示用）
    avatarUrl: '',
    nickName: '',
    points: 0,
    totalPoints: 0,
    couponCount: 0,
    records: [],
    saving: false
  },

  onShow: function () {
    // 登录完成后才能请求用户信息（与首页、菜单页写法一致）
    if (app.globalData.loginReady) {
      this.refresh()
    } else {
      app.loginReadyCallback = () => this.refresh()
    }
  },

  // 刷新整个页面数据
  refresh: function () {
    const isLogin = app.globalData.isLogin
    this.setData({ isLogin: isLogin })
    if (isLogin) {
      this.loadInfo()
      this.loadRecord()
    } else {
      this.setData({
        avatar: '',
        avatarUrl: '',
        nickName: '',
        points: 0,
        totalPoints: 0,
        couponCount: 0,
        records: []
      })
    }
  },

  // 加载用户信息（昵称、头像、积分）
  loadInfo: function () {
    fetch('/user/info').then((res) => {
      if (!res || !res.id) return
      this.setData({
        avatar: res.avatar || '',
        avatarUrl: res.avatar_url || '',
        nickName: res.nickname || '',
        points: res.points || 0,
        totalPoints: res.total_points || 0,
        couponCount: res.coupon_count || 0
      })
    }).catch((err) => {
      console.log('加载用户信息失败', err)
    })
  },

  // 加载消费记录
  loadRecord: function () {
    fetch('/food/record').then((res) => {
      this.setData({ records: res.list || [] })
    }).catch((err) => {
      console.log('加载消费记录失败', err)
    })
  },

  // 选择头像：拿到临时路径后立即上传到后端保存
  onChooseAvatar: function (e) {
    const tempPath = e.detail.avatarUrl
    if (!tempPath) return
    wx.showLoading({ title: '上传中...' })
    fetch.upload('/user/uploadAvatar', tempPath, 'avatarFile').then((res) => {
      wx.hideLoading()
      if (res && res.avatar_url) {
        this.setData({
          avatar: res.avatar || '',
          avatarUrl: res.avatar_url
        })
        wx.showToast({ title: '头像已更新', icon: 'success' })
      } else {
        wx.showToast({ title: '头像上传失败，请先确认已登录', icon: 'none' })
      }
    }).catch((err) => {
      wx.hideLoading()
      console.log('头像上传失败', err)
      wx.showToast({ title: '头像上传失败，请检查网络', icon: 'none' })
    })
  },

  // 预览头像（wx.previewImage）
  previewAvatar: function () {
    if (!this.data.avatarUrl) {
      wx.showToast({ title: '请先选择头像', icon: 'none' })
      return
    }
    wx.previewImage({
      current: this.data.avatarUrl,
      urls: [this.data.avatarUrl]
    })
  },

  // 输入昵称
  onNickname: function (e) {
    this.setData({ nickName: e.detail.value })
  },

  // 保存昵称（连同当前头像路径一起提交）
  saveProfile: function () {
    const nickname = (this.data.nickName || '').trim()
    if (!nickname) {
      wx.showToast({ title: '请输入昵称', icon: 'none' })
      return
    }
    if (this.data.saving) return
    this.setData({ saving: true })
    fetch('/user/updateProfile', {
      nickname: nickname,
      avatar: this.data.avatar
    }).then((res) => {
      this.setData({ saving: false })
      if (res && res.success) {
        this.setData({ nickName: nickname })
        wx.showToast({ title: '保存成功', icon: 'success' })
      } else {
        wx.showToast({ title: (res && res.message) || '保存失败', icon: 'none' })
      }
    }).catch((err) => {
      this.setData({ saving: false })
      console.log('保存昵称失败', err)
      wx.showToast({ title: '保存失败，请检查网络', icon: 'none' })
    })
  },

  // 退出登录
  logout: function () {
    wx.showModal({
      title: '退出登录',
      content: '退出后需要重新登录才能查看订单、收藏和积分，确定退出吗？',
      confirmText: '退出',
      confirmColor: '#ff4d4f',
      success: (r) => {
        if (!r.confirm) return
        fetch('/user/logout', {}).then((res) => {
          app.globalData.isLogin = false
          // 清除本地搜索历史缓存
          wx.removeStorageSync('searchHistory')
          this.setData({
            isLogin: false,
            avatar: '',
            avatarUrl: '',
            nickName: '',
            points: 0,
            totalPoints: 0,
            couponCount: 0,
            records: []
          })
          wx.showToast({ title: '已退出登录', icon: 'none' })
        }).catch((err) => {
          console.log('退出登录失败', err)
          wx.showToast({ title: '退出失败，请检查网络', icon: 'none' })
        })
      }
    })
  },

  // 未登录时的微信登录按钮
  doLogin: function () {
    wx.showLoading({ title: '登录中...' })
    wx.login({
      success: (res) => {
        fetch('/user/login?js_code=' + res.code).then((result) => {
          wx.hideLoading()
          if (result && result.isLogin) {
            app.globalData.isLogin = true
            app.globalData.loginReady = true
            wx.showToast({ title: '登录成功', icon: 'success' })
            this.refresh()
          } else {
            wx.showToast({ title: (result && result.message) || '登录失败', icon: 'none' })
          }
        }).catch(() => {
          wx.hideLoading()
          wx.showToast({ title: '登录失败，请检查后端是否启动', icon: 'none' })
        })
      },
      fail: () => {
        wx.hideLoading()
        wx.showToast({ title: '微信登录失败', icon: 'none' })
      }
    })
  }
})
