<template>
  <div>
    <h3>商品详情</h3>
    <input v-model="pid" placeholder="输入商品id"/>
    <button @click="query">查询</button>
    <div v-if="item">
      <!-- 展示在线图片 -->
      <img :src="item.imgUrl" style="width:240px" alt="商品图">
      <br>
      名称：{{item.productName}} <br/>
      价格：{{item.price}} <br/>
      库存：{{item.stock}}
    </div>
  </div>
</template>
<script setup>
import { ref, onUnmounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus' // ✅ 补上

let ws = null;
let reconnectTimer = null; // 重连定时器单独保存
const userId = 5; // 调试用，正式项目从token解析

const pid = ref(1)
const item = ref(null)
const query = async ()=>{
  const res = await axios.get(`/api/product/${pid.value}`)
  item.value = res.data
}

function initWs() {
  // 防止重复创建ws
  if(ws && (ws.readyState === WebSocket.OPEN || ws.readyState === WebSocket.CONNECTING)){
    return
  }
  ws = new WebSocket(`ws://127.0.0.1:8080/ws/push/${userId}`)

  ws.onopen = () => {
    console.log("ws连接成功")
    clearTimeout(reconnectTimer)
  }

  ws.onmessage = (event) => {
    try{
      const data = JSON.parse(event.data)
      if(data.type === "PAY_SUCCESS"){
        ElMessage.success("✅ 支付成功！订单：" + data.orderId)
        // 这里可以写刷新订单、关闭弹窗逻辑
      }
    }catch(e){
      console.error("ws消息解析失败", event.data, e)
    }
  }

  ws.onclose = () => {
    console.log("ws断开，3s后重连")
    reconnectTimer = setTimeout(initWs,3000)
  }

  ws.onerror = (err) => {
    console.error("ws异常", err)
  }
}

// 页面加载初始化
initWs()

// 页面销毁：关闭ws + 清除重连定时器
onUnmounted(()=>{
  clearTimeout(reconnectTimer)
  if(ws) {
    ws.close()
  }
})
</script>
