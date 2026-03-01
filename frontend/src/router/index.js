import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import AdminLayout from '../views/admin/AdminLayout.vue'
import UserManageView from '../views/admin/UserManageView.vue'
import ItemManageView from '../views/admin/ItemManageView.vue'
import DashboardView from '../views/admin/DashboardView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import HomeView from '../views/consumer/HomeView.vue'
import SearchView from '../views/consumer/SearchView.vue'
import ItemDetailView from '../views/consumer/ItemDetailView.vue'
import ProfileView from '../views/consumer/ProfileView.vue'

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/login', name: 'Login', component: LoginView },
  { path: '/register', name: 'Register', component: RegisterView },
  { path: '/home', name: 'Home', component: HomeView },
  { path: '/search', name: 'Search', component: SearchView },
  { path: '/item/:itemId', name: 'ItemDetail', component: ItemDetailView },
  { path: '/profile', redirect: '/profile/history' },
  { path: '/profile/history', name: 'ProfileHistory', component: ProfileView },
  { path: '/profile/reviews', name: 'ProfileReviews', component: ProfileView },
  { path: '/profile/favorites', name: 'ProfileFavorites', component: ProfileView },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: DashboardView },
      { path: 'users', name: 'UserManage', component: UserManageView },
      { path: 'items', name: 'ItemManage', component: ItemManageView }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const auth = useAuthStore()
  const needAuth = to.path.startsWith('/profile') || to.path.startsWith('/admin')
  if (needAuth && !auth.token) {
    next('/login')
    return
  }
  if (to.path.startsWith('/admin') && auth.userInfo?.role !== 1) {
    next('/home')
    return
  }
  next()
})

export default router
