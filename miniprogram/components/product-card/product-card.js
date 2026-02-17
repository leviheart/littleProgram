/**
 * ========================================
 * 商品卡片组件
 * ========================================
 * 
 * 功能概述：
 * 用于展示商品信息的卡片组件。
 * 支持横向滚动和网格两种展示模式。
 * 
 * 属性说明：
 * - product: 商品数据对象
 * - mode: 展示模式（scroll/grid）
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */

const { formatPrice } = require('../../utils/util')

Component({
  /**
   * 组件属性
   */
  properties: {
    // 商品数据
    product: {
      type: Object,
      value: {}
    },
    // 展示模式
    mode: {
      type: String,
      value: 'grid' // scroll / grid
    }
  },

  /**
   * 组件数据
   */
  data: {
    // 格式化后的价格
    priceText: '0.00',
    // 格式化后的原价
    originalPriceText: ''
  },

  /**
   * 组件生命周期
   */
  lifetimes: {
    attached() {
      this.formatPrices()
    }
  },

  /**
   * 属性观察器
   */
  observers: {
    'product.price': function(price) {
      this.formatPrices()
    },
    'product.originalPrice': function(originalPrice) {
      this.formatPrices()
    }
  },

  /**
   * 组件方法
   */
  methods: {
    /**
     * 格式化价格
     */
    formatPrices() {
      const { product } = this.properties
      this.setData({
        priceText: formatPrice(product.price),
        originalPriceText: product.originalPrice ? formatPrice(product.originalPrice) : ''
      })
    },

    /**
     * 点击商品卡片
     */
    onTap() {
      const { product } = this.properties
      this.triggerEvent('tap', { product })
    }
  }
})
