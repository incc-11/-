// pages/search/search.js
// 菜品搜索页：关键字防抖搜索、分类/排序/价格筛选、热门搜索、搜索历史、分页加载
const fetch = require('../../utils/fetch.js')
const app = getApp()

// 搜索历史在本地缓存中的 key
const HISTORY_KEY = 'searchHistory'

Page({
  data: {
    keyword: '',
    // 分类 picker：下标与 id 一一对应
    categoryIndex: 0,
    categoryNames: ['全部分类'],
    categoryIds: [0],
    // 排序 picker：下标与后端排序参数一一对应
    sortIndex: 0,
    sortNames: ['默认排序', '价格从低到高', '价格从高到低'],
    sortValues: ['', 'price_asc', 'price_desc'],
    // 价格上限，0 表示不限
    maxPrice: 0,
    hotWords: [],
    history: [],
    results: [],
    total: 0,
    page: 1,
    hasMore: false,
    loading: false,
    searched: false,
    hasQuery: false,
    cartCount: 0
  },

  onLoad: function () {
    this.timer = null
    this.loadHistory()
    if (app.globalData.loginReady) {
      this.loadBaseData()
    } else {
      app.loginReadyCallback = () => this.loadBaseData()
    }
  },

  onShow: function () {
    this.updateCartCount()
  },

  onUnload: function () {
    if (this.timer) clearTimeout(this.timer)
  },

  // 加载热门搜索词与菜品分类
  loadBaseData: function () {
    fetch('/food/hotSearch').then((res) => {
      if (Array.isArray(res)) this.setData({ hotWords: res })
    }).catch((err) => {
      console.log('加载热门搜索失败', err)
    })
    fetch('/food/categories').then((res) => {
      const names = ['全部分类']
      const ids = [0]
      ;(res || []).forEach((c) => {
        names.push(c.name)
        ids.push(c.id)
      })
      this.setData({ categoryNames: names, categoryIds: ids })
    }).catch((err) => {
      console.log('加载分类失败', err)
    })
  },

  // 读取本地搜索历史
  loadHistory: function () {
    const history = wx.getStorageSync(HISTORY_KEY)
    if (Array.isArray(history)) {
      this.setData({ history: history })
    }
  },

  // 保存搜索历史（去重、最多 10 条）
  saveHistory: function (word) {
    let history = this.data.history.slice()
    history = history.filter((w) => w !== word)
    history.unshift(word)
    if (history.length > 10) history = history.slice(0, 10)
    this.setData({ history: history })
    wx.setStorageSync(HISTORY_KEY, history)
  },

  // 清空搜索历史
  clearHistory: function () {
    wx.showModal({
      title: '清空搜索历史',
      content: '确定清空本地搜索历史吗？',
      success: (r) => {
        if (r.confirm) {
          wx.removeStorageSync(HISTORY_KEY)
          this.setData({ history: [] })
        }
      }
    })
  },

  // 输入关键字：300ms 防抖，输入停顿后才发请求
  onKeywordInput: function (e) {
    const keyword = e.detail.value
    this.setData({ keyword: keyword })
    if (this.timer) clearTimeout(this.timer)
    this.timer = setTimeout(() => {
      this.checkQueryAndSearch()
    }, 300)
  },

  // 回车立即搜索
  onKeywordConfirm: function (e) {
    if (this.timer) clearTimeout(this.timer)
    this.setData({ keyword: e.detail.value })
    this.checkQueryAndSearch()
  },

  // 点击清空按钮
  clearKeyword: function () {
    if (this.timer) clearTimeout(this.timer)
    this.setData({
      keyword: '',
      results: [],
      total: 0,
      searched: false,
      hasQuery: false,
      hasMore: false
    })
  },

  // 分类选择变化
  onCategoryChange: function (e) {
    this.setData({ categoryIndex: Number(e.detail.value) })
    this.checkQueryAndSearch()
  },

  // 排序选择变化
  onSortChange: function (e) {
    this.setData({ sortIndex: Number(e.detail.value) })
    this.checkQueryAndSearch()
  },

  // 拖动滑块过程中只更新显示的数字
  onPriceChanging: function (e) {
    this.setData({ maxPrice: e.detail.value })
  },

  // 松开滑块后触发搜索
  onPriceChange: function (e) {
    this.setData({ maxPrice: e.detail.value })
    this.checkQueryAndSearch()
  },

  // 重置所有筛选条件
  resetFilters: function () {
    this.setData({
      keyword: '',
      categoryIndex: 0,
      sortIndex: 0,
      maxPrice: 0
    })
    this.checkQueryAndSearch()
  },

  // 判断是否有搜索条件：没有则显示热门与历史，有则搜索
  checkQueryAndSearch: function () {
    const kw = (this.data.keyword || '').trim()
    const hasQuery = !!kw || this.data.categoryIndex > 0 || this.data.sortIndex > 0 || this.data.maxPrice > 0
    if (!hasQuery) {
      this.setData({
        hasQuery: false,
        results: [],
        total: 0,
        searched: false,
        hasMore: false
      })
      return
    }
    if (kw) this.saveHistory(kw)
    this.setData({ hasQuery: true })
    this.doSearch(1)
  },

  // 点击热门词或历史词
  searchTag: function (e) {
    const word = e.currentTarget.dataset.word
    this.setData({ keyword: word })
    this.checkQueryAndSearch()
  },

  // 请求搜索接口，page 为页码（从 1 开始）
  doSearch: function (page) {
    if (this.data.loading && page > 1) return
    this.setData({ loading: true })

    const params = { page: page }
    const kw = (this.data.keyword || '').trim()
    if (kw) params.keyword = kw
    const categoryId = this.data.categoryIds[this.data.categoryIndex]
    if (categoryId) params.categoryId = categoryId
    const sort = this.data.sortValues[this.data.sortIndex]
    if (sort) params.sort = sort
    if (this.data.maxPrice > 0) params.maxPrice = this.data.maxPrice

    fetch('/food/search', params, 'get').then((res) => {
      const list = (res && res.list) || []
      const total = (res && res.total) || 0
      const results = page === 1 ? list : this.data.results.concat(list)
      this.setData({
        results: results,
        total: total,
        page: page,
        searched: true,
        loading: false,
        hasMore: results.length < total
      })
    }).catch((err) => {
      console.log('搜索失败', err)
      this.setData({ loading: false })
      wx.showToast({ title: '搜索失败，请检查网络', icon: 'none' })
    })
  },

  // 上拉触底加载下一页
  onReachBottom: function () {
    if (this.data.hasQuery && this.data.hasMore && !this.data.loading) {
      this.doSearch(this.data.page + 1)
    }
  },

  // 收藏状态变化
  onFavoriteChange: function (e) {
    const detail = e.detail
    const results = this.data.results
    results.forEach((item) => {
      if (item.id === detail.foodId) {
        item.is_favorite = detail.isFavorite
      }
    })
    this.setData({ results: results })
  },

  // 加入购物车（写入全局购物车）
  addToCart: function (e) {
    const id = Number(e.currentTarget.dataset.id)
    app.addToCart(id, 1)
    this.updateCartCount()
    wx.showToast({ title: '已加入购物车', icon: 'none' })
  },

  updateCartCount: function () {
    this.setData({ cartCount: app.getCartCount() })
  },

  // 点击菜品卡片：进入菜单页对应分类并滚动到该菜品
  goFood: function (e) {
    const dataset = e.currentTarget.dataset
    wx.navigateTo({
      url: '/pages/list/list?categoryId=' + dataset.categoryId + '&foodId=' + dataset.id
    })
  },

  // 去菜单页结算：如果页面栈中已有菜单页就直接返回，否则打开菜单页
  goCart: function () {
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
  }
})
