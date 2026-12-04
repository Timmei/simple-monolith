<template>
  <div>
    <h3>登录</h3>
    <input v-model="form.username" placeholder="账号"/>
    <input v-model="form.password" type="password" placeholder="密码"/>
    <button @click="doLogin">提交登录</button>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'

const form = ref({
  username: 'admin',
  password: '123456'
})

const doLogin = async () => {
  const res = await axios.post('/api/user/login', form.value)
  if(res.data.code === 200){
    // 登录成功，把token存入localStorage
    localStorage.setItem('token', res.data.token)
    alert('登录成功')
    // 跳转到用户列表页
    location.href = '/'
  }else{
    alert(res.data.msg)
  }
}
</script>
