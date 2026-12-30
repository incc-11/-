// components/favorite-btn/favorite-btn.js
// 自定义收藏按钮组件（教材 7-1 自定义组件的写法：properties + methods + triggerEvent）
// 使用方式：<favorite-btn foodId="{{item.id}}" isFavorite="{{item.is_favorite}}" bind:change="onFavoriteChange" />
const fetch = require('../../utils/fetch.js')

Component({
  properties: {
    // 菜品 id
    foodId: {
      type: Number,
      value: 0
    },
    // 父页面传入的收藏状态
    isFavorite: {
      type: Boolean,
      value: false
    }
  },

  data: {
    // 组件内部维护的收藏状态，用于切换红心样式
    active: false,
    loading: false
  },

  observers: {
    // 父页面的 isFavorite 变化时（如列表重新加载）同步到组件内部
    'isFavorite': function (value) {
      this.setData({ active: !!value })
    }
  },

  methods: {
    onTap: function () {
      if (this.data.loading) return
      const foodId = this.data.foodId
      if (!foodId) return

      this.setData({ loading: true })
      // 调用后端收藏切换接口
      fetch('/favorite/toggle', { foodId: foodId }).then((res) => {
        this.setData({ loading: false })
        if (res && res.success) {
          this.setData({ active: !!res.isFavorite })
          wx.showToast({
            title: res.message || (res.isFavorite ? '收藏成功' : '已取消收藏'),
            icon: 'none'
          })
          // 通知父页面更新列表中的收藏状态
          this.triggerEvent('change', {
            foodId: foodId,
            isFavorite: !!res.isFavorite
          })
        } else {
          wx.showToast({
            title: (res && res.message) || '操作失败',
            icon: 'none'
          })
        }
      }).catch(() => {
        this.setData({ loading: false })
        wx.showToast({ title: '操作失败，请检查网络', icon: 'none' })
      })
    }
  }
})
