<template>
  <div style="padding:20px">
    <h2>用户管理</h2>
    <button @click="productList">商品管理</button>
    <button @click="logout">退出登录</button>
    <div style="margin:10px 0">
      <input v-model="form.username" placeholder="名字"/>
      <input v-model="form.age" placeholder="年龄" type="number"/>
      <button @click="handleAdd">新增</button>
    </div>
    <table border="1" cellpadding="6">
      <thead>
        <tr>
          <th>id</th>
          <th>姓名</th>
          <th>年龄</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in list" :key="item.id">
          <td>{{item.id}}</td>
          <td>{{item.username}}</td>
          <td>{{item.age}}</td>
          <td><button @click="handleDel(item.id)">删除</button></td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref, onMounted } from 'vue'
import { getUserList, addUser, delUser } from '../api/user'

const list = ref([])
const form = ref({
  username: '',
  age: ''
})

const productList = () => {
  location.href = '/product'
}

// 退出登录
const logout = () => {
  // 清除前端本地token
  localStorage.removeItem('token')
  // 跳转到登录页
  location.href = '/login'
}

async function loadList() {
  const res = await getUserList()
  list.value = res.data
}
async function handleAdd() {
  await addUser(form.value)
  form.value = {username:'',age:''}
  loadList()
}
async function handleDel(id) {
  await delUser(id)
  loadList()
}

onMounted(()=>{
  loadList()
})
</script>
