// router/index.js
import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {path:'/', component:()=>import('../views/UserList.vue')},
    {path:'/login', component:()=>import('../views/Login.vue')},
    {path:'/product', component:()=>import('../views/Product.vue')}
  ]
})

router.beforeEach((to, from, next)=>{
  const token = localStorage.getItem('token')
  if(to.path !== '/login' && !token){
    next('/login')
  }else{
    next()
  }
})
export default router
