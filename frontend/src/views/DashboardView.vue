<template>
  <div class="page dashboard-page">
    <div class="dashboard-shell">
      <header class="hero-card">
        <div class="hero-main">
          <p class="hero-kicker">SaaS Workspace</p>
          <h1>{{ t('common.systemName') }}</h1>
          <p class="hero-meta">{{ auth.username }} · {{ roleName }}</p>
          <div class="cap-grid">
            <el-tag v-for="item in roleCapabilities" :key="item" type="info" effect="plain">{{ item }}</el-tag>
          </div>
        </div>
        <div class="hero-actions">
          <LanguageSwitch />
          <el-button @click="reloadAll">{{ t('common.refresh') }}</el-button>
          <el-button type="danger" plain @click="logout">{{ t('common.logout') }}</el-button>
        </div>
      </header>

      <section class="kpi-grid">
        <article class="kpi-card kpi-accent">
          <p>{{ t('dashboard.todayOrders') }}</p>
          <strong>{{ dashboard.todayOrders || 0 }}</strong>
        </article>
        <article class="kpi-card">
          <p>{{ t('dashboard.kpi.visibleOrders') }}</p>
          <strong>{{ orders.length }}</strong>
        </article>
        <article v-if="canSeeSettlement" class="kpi-card">
          <p>{{ t('dashboard.kpi.visibleSettlement') }}</p>
          <strong>{{ settlementRows.length }}</strong>
        </article>
        <article v-if="canManageUsers" class="kpi-card">
          <p>{{ t('dashboard.kpi.userCount') }}</p>
          <strong>{{ users.length }}</strong>
        </article>
        <article class="kpi-card">
          <p>{{ t('dashboard.statusStats') }}</p>
          <div class="status-pills">
            <el-tag v-for="row in statusList" :key="row.status" type="success" effect="light">{{ row.status }}: {{ row.total }}</el-tag>
          </div>
        </article>
      </section>

      <section class="workspace-grid">
        <aside class="workspace-left">
          <el-card class="panel-card" shadow="never">
            <template #header>
              <div class="panel-title">{{ t('dashboard.workspace.operations') }}</div>
            </template>

            <el-collapse v-model="activePanels" class="ops-collapse">
              <el-collapse-item v-if="canManageVehicle" name="vehicle" :title="t('dashboard.vehicle.title')">
                <el-form :model="vehicleForm" label-position="top" class="compact-form">
                  <el-form-item :label="t('dashboard.vehicle.customerId')"><el-input v-model.number="vehicleForm.customerId" /></el-form-item>
                  <el-form-item :label="t('dashboard.vehicle.plateNo')"><el-input v-model="vehicleForm.plateNo" /></el-form-item>
                  <el-form-item :label="t('dashboard.vehicle.vin')"><el-input v-model="vehicleForm.vin" /></el-form-item>
                  <el-form-item :label="t('dashboard.vehicle.brand')"><el-input v-model="vehicleForm.brand" /></el-form-item>
                  <el-form-item :label="t('dashboard.vehicle.model')"><el-input v-model="vehicleForm.model" /></el-form-item>
                  <el-form-item :label="t('dashboard.vehicle.year')"><el-input v-model.number="vehicleForm.manufactureYear" /></el-form-item>
                  <el-button type="primary" @click="createVehicle">{{ t('dashboard.vehicle.save') }}</el-button>
                </el-form>
              </el-collapse-item>

              <el-collapse-item v-if="canCreateOrder" name="order" :title="t('dashboard.order.createAssignTitle')">
                <el-form :model="orderForm" label-position="top" class="compact-form">
                  <el-form-item :label="t('dashboard.order.vehicleId')"><el-input v-model.number="orderForm.vehicleId" /></el-form-item>
                  <el-form-item :label="t('dashboard.order.symptom')"><el-input v-model="orderForm.symptom" /></el-form-item>
                  <el-form-item :label="t('dashboard.order.estimatedDelivery')">
                    <el-date-picker v-model="orderForm.estimatedDelivery" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" />
                  </el-form-item>
                  <el-form-item :label="t('dashboard.order.adviserId')"><el-input v-model.number="orderForm.adviserId" /></el-form-item>
                  <el-button type="primary" @click="createOrder">{{ t('dashboard.order.create') }}</el-button>
                </el-form>

                <el-divider />

                <el-form :model="assignForm" class="compact-form" label-position="top">
                  <el-form-item :label="t('dashboard.order.orderId')"><el-input v-model.number="assignForm.orderId" /></el-form-item>
                  <el-form-item :label="t('dashboard.order.technicianId')"><el-input v-model.number="assignForm.technicianId" /></el-form-item>
                  <el-button type="primary" @click="assign">{{ t('common.assign') }}</el-button>
                </el-form>
              </el-collapse-item>

              <el-collapse-item v-if="canRepairOperate" name="repair" :title="t('dashboard.repair.title')">
                <el-form :model="itemForm" class="compact-form" label-position="top">
                  <el-form-item :label="t('dashboard.order.orderId')"><el-input v-model.number="itemForm.orderId" /></el-form-item>
                  <el-form-item :label="t('dashboard.repair.itemName')"><el-input v-model="itemForm.itemName" /></el-form-item>
                  <el-form-item :label="t('dashboard.repair.laborHours')"><el-input v-model.number="itemForm.laborHours" /></el-form-item>
                  <el-form-item :label="t('dashboard.repair.laborFee')"><el-input v-model.number="itemForm.laborFee" /></el-form-item>
                  <el-button @click="addItem">{{ t('dashboard.repair.addItem') }}</el-button>
                </el-form>

                <el-divider />

                <el-form :model="issueForm" class="compact-form" label-position="top">
                  <el-form-item :label="t('dashboard.order.orderId')"><el-input v-model.number="issueForm.orderId" /></el-form-item>
                  <el-form-item :label="t('dashboard.repair.partId')"><el-input v-model.number="issueForm.partId" /></el-form-item>
                  <el-form-item :label="t('dashboard.repair.quantity')"><el-input v-model.number="issueForm.quantity" /></el-form-item>
                  <el-form-item :label="t('dashboard.repair.operatorId')"><el-input v-model.number="issueForm.operatorId" /></el-form-item>
                  <el-button @click="issuePart">{{ t('dashboard.repair.issuePart') }}</el-button>
                </el-form>

                <el-divider />

                <el-form :model="statusForm" class="compact-form" label-position="top">
                  <el-form-item :label="t('dashboard.order.orderId')"><el-input v-model.number="statusForm.orderId" /></el-form-item>
                  <el-form-item :label="t('dashboard.repair.status')">
                    <el-select v-model="statusForm.status" style="width: 100%">
                      <el-option :label="t('status.waiting')" value="WAITING_RECEIVE" />
                      <el-option :label="t('status.repairing')" value="REPAIRING" />
                      <el-option :label="t('status.pendingSettlement')" value="PENDING_SETTLEMENT" />
                    </el-select>
                  </el-form-item>
                  <el-button @click="updateStatus">{{ t('dashboard.repair.updateStatus') }}</el-button>
                </el-form>
              </el-collapse-item>

              <el-collapse-item v-if="canSettle" name="settlement" :title="t('dashboard.settlement.title')">
                <el-form :model="settleForm" class="compact-form" label-position="top">
                  <el-form-item :label="t('dashboard.order.orderId')"><el-input v-model.number="settleForm.orderId" /></el-form-item>
                  <el-form-item :label="t('dashboard.settlement.cashierId')"><el-input v-model.number="settleForm.operatorId" /></el-form-item>
                  <el-form-item :label="t('dashboard.settlement.method')">
                    <el-select v-model="settleForm.paymentMethod" style="width: 100%">
                      <el-option label="WECHAT" value="WECHAT" />
                      <el-option label="ALIPAY" value="ALIPAY" />
                      <el-option label="CASH" value="CASH" />
                    </el-select>
                  </el-form-item>
                  <el-button type="success" @click="settle">{{ t('dashboard.settlement.settle') }}</el-button>
                </el-form>
              </el-collapse-item>
            </el-collapse>
          </el-card>
        </aside>

        <section class="workspace-right">
          <el-card class="panel-card" shadow="never">
            <template #header>
              <div class="table-header">
                <span>{{ orderTableTitle }}</span>
                <el-input
                  v-model="orderKeyword"
                  class="table-search"
                  :placeholder="t('dashboard.workspace.searchOrders')"
                  clearable
                />
              </div>
            </template>
            <el-table :data="filteredOrders" stripe>
              <el-table-column prop="id" :label="t('dashboard.table.id')" width="80" />
              <el-table-column prop="orderNo" :label="t('dashboard.table.orderNo')" min-width="170" />
              <el-table-column prop="vehicleId" :label="t('dashboard.order.vehicleId')" width="100" />
              <el-table-column prop="status" :label="t('dashboard.table.status')" width="170" />
              <el-table-column prop="symptom" :label="t('dashboard.order.symptom')" min-width="200" />
              <el-table-column prop="createdAt" :label="t('dashboard.table.createdAt')" min-width="180" />
            </el-table>
          </el-card>

          <el-card v-if="canSeeSettlement" class="panel-card" shadow="never">
            <template #header>
              <div class="table-header">
                <span>{{ t('dashboard.table.settlementView') }}</span>
                <el-input
                  v-model="settlementKeyword"
                  class="table-search"
                  :placeholder="t('dashboard.workspace.searchSettlement')"
                  clearable
                />
              </div>
            </template>
            <el-table :data="filteredSettlementRows" stripe>
              <el-table-column prop="order_id" :label="t('dashboard.table.id')" width="80" />
              <el-table-column prop="order_no" :label="t('dashboard.table.orderNo')" min-width="150" />
              <el-table-column prop="customer_name" :label="t('dashboard.table.customer')" width="110" />
              <el-table-column prop="plate_no" :label="t('dashboard.vehicle.plateNo')" width="110" />
              <el-table-column prop="labor_total" :label="t('dashboard.table.laborTotal')" width="100" />
              <el-table-column prop="part_total" :label="t('dashboard.table.partTotal')" width="100" />
              <el-table-column prop="total_amount" :label="t('dashboard.table.totalAmount')" width="110" />
              <el-table-column prop="payment_method" :label="t('dashboard.table.paymentMethod')" width="120" />
              <el-table-column prop="settled_at" :label="t('dashboard.table.settledAt')" min-width="180" />
            </el-table>
          </el-card>

          <el-card v-if="canManageCustomer" class="panel-card" shadow="never">
            <template #header>
              <div class="table-header">
                <span>{{ t('dashboard.customer.manageTitle') }}</span>
                <div class="table-toolbar">
                  <el-button size="small" @click="loadCustomers">{{ t('common.refresh') }}</el-button>
                  <el-button size="small" type="primary" @click="openCreateCustomerDialog">{{ t('dashboard.customer.create') }}</el-button>
                </div>
              </div>
            </template>
            <el-input
              v-model="customerKeyword"
              class="table-search table-search-block"
              :placeholder="t('dashboard.workspace.searchCustomers')"
              clearable
            />
            <el-table :data="filteredCustomers" v-loading="customersLoading" stripe>
              <el-table-column prop="id" :label="t('dashboard.table.id')" width="80" />
              <el-table-column prop="name" :label="t('dashboard.customer.name')" min-width="120" />
              <el-table-column prop="phone" :label="t('dashboard.customer.phone')" min-width="140" />
              <el-table-column prop="address" :label="t('dashboard.customer.address')" min-width="180" />
              <el-table-column prop="createdAt" :label="t('dashboard.table.createdAt')" min-width="180" />
              <el-table-column :label="t('dashboard.customer.actions')" width="180">
                <template #default="scope">
                  <el-button size="small" @click="openEditCustomerDialog(scope.row)">{{ t('dashboard.customer.edit') }}</el-button>
                  <el-button size="small" type="danger" plain @click="confirmDeleteCustomer(scope.row)">{{ t('dashboard.customer.delete') }}</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>

          <el-card v-if="canManageUsers" class="panel-card" shadow="never">
            <template #header>
              <div class="table-header">
                <span>{{ t('dashboard.user.title') }}</span>
                <div class="table-toolbar">
                  <el-button size="small" @click="loadUsers">{{ t('common.refresh') }}</el-button>
                  <el-button size="small" type="primary" @click="openCreateUserDialog">{{ t('dashboard.user.create') }}</el-button>
                </div>
              </div>
            </template>
            <el-table :data="users" v-loading="usersLoading" stripe>
              <el-table-column prop="id" :label="t('dashboard.table.id')" width="70" />
              <el-table-column prop="username" :label="t('dashboard.user.username')" min-width="120" />
              <el-table-column prop="fullName" :label="t('dashboard.user.fullName')" min-width="120" />
              <el-table-column prop="role" :label="t('dashboard.user.role')" min-width="130" />
              <el-table-column prop="status" :label="t('dashboard.user.status')" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">{{ scope.row.status === 1 ? t('dashboard.user.statusEnabled') : t('dashboard.user.statusDisabled') }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column :label="t('dashboard.user.actions')" width="220">
                <template #default="scope">
                  <el-button size="small" @click="openEditUserDialog(scope.row)">{{ t('dashboard.user.edit') }}</el-button>
                  <el-button size="small" type="warning" plain @click="openResetPasswordDialog(scope.row)">{{ t('dashboard.user.resetPassword') }}</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </section>
      </section>
    </div>

    <el-dialog
      v-model="customerDialogVisible"
      :title="customerDialogMode === 'create' ? t('dashboard.customer.create') : t('dashboard.customer.edit')"
      width="480px"
    >
      <el-form :model="customerForm" label-position="top">
        <el-form-item :label="t('dashboard.customer.name')">
          <el-input v-model="customerForm.name" />
        </el-form-item>
        <el-form-item :label="t('dashboard.customer.phone')">
          <el-input v-model="customerForm.phone" />
        </el-form-item>
        <el-form-item :label="t('dashboard.customer.address')">
          <el-input v-model="customerForm.address" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="customerDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitCustomer">{{ t('common.confirm') }}</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="userDialogVisible" :title="userDialogMode === 'create' ? t('dashboard.user.create') : t('dashboard.user.edit')" width="480px">
      <el-form :model="userForm" label-position="top">
        <el-form-item :label="t('dashboard.user.username')" v-if="userDialogMode === 'create'">
          <el-input v-model="userForm.username" />
        </el-form-item>
        <el-form-item :label="t('dashboard.user.password')" v-if="userDialogMode === 'create'">
          <el-input v-model="userForm.password" type="password" show-password />
        </el-form-item>
        <el-form-item :label="t('dashboard.user.fullName')">
          <el-input v-model="userForm.fullName" />
        </el-form-item>
        <el-form-item :label="t('dashboard.user.role')">
          <el-select v-model="userForm.role" style="width: 100%">
            <el-option v-for="roleOpt in editableRoles" :key="roleOpt" :label="roleLabel(roleOpt)" :value="roleOpt" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('dashboard.user.status')">
          <el-select v-model="userForm.status" style="width: 100%">
            <el-option :label="t('dashboard.user.statusEnabled')" :value="1" />
            <el-option :label="t('dashboard.user.statusDisabled')" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitUser">{{ t('common.confirm') }}</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="resetPwdDialogVisible" :title="t('dashboard.user.resetPassword')" width="420px">
      <el-form :model="resetPwdForm" label-position="top">
        <el-form-item :label="t('dashboard.user.newPassword')">
          <el-input v-model="resetPwdForm.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetPwdDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitResetPassword">{{ t('common.confirm') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import {
  addItemApi,
  assignApi,
  createCustomerApi,
  deleteCustomerApi,
  createOrderApi,
  createUserApi,
  createVehicleApi,
  dashboardApi,
  getCustomersApi,
  getOrdersApi,
  getUsersApi,
  issuePartApi,
  resetUserPasswordApi,
  settlementViewApi,
  settleApi,
  updateCustomerApi,
  updateStatusApi,
  updateUserApi
} from '../api/modules'
import LanguageSwitch from '../components/LanguageSwitch.vue'
import { useLocale } from '../composables/useLocale'

const router = useRouter()
const auth = useAuthStore()
const { t } = useLocale()

const dashboard = ref({})
const orders = ref([])
const settlementRows = ref([])
const customers = ref([])
const customersLoading = ref(false)
const users = ref([])
const usersLoading = ref(false)

const activePanels = ref(['order', 'repair'])
const orderKeyword = ref('')
const settlementKeyword = ref('')
const customerKeyword = ref('')

const customerDialogVisible = ref(false)
const customerDialogMode = ref('create')
const editingCustomerId = ref(null)
const userDialogVisible = ref(false)
const userDialogMode = ref('create')
const editingUserId = ref(null)
const resetPwdDialogVisible = ref(false)
const resetPwdUserId = ref(null)

const customerForm = reactive({ name: '', phone: '', address: '' })
const vehicleForm = reactive({ customerId: 1, plateNo: '', vin: '', brand: '', model: '', manufactureYear: 2020 })
const orderForm = reactive({ vehicleId: 1, symptom: '', estimatedDelivery: '', adviserId: 2 })
const assignForm = reactive({ orderId: null, technicianId: 3 })
const itemForm = reactive({ orderId: null, itemName: '', laborHours: 1.5, laborFee: 120, remark: '' })
const issueForm = reactive({ orderId: null, partId: 1, quantity: 1, operatorId: 3 })
const statusForm = reactive({ orderId: null, status: 'PENDING_SETTLEMENT' })
const settleForm = reactive({ orderId: null, operatorId: 4, paymentMethod: 'WECHAT' })

const userForm = reactive({ username: '', password: '', fullName: '', role: 'TECHNICIAN', status: 1 })
const resetPwdForm = reactive({ newPassword: '' })

const role = computed(() => auth.role || '')
const roleName = computed(() => {
  const key = `role.${role.value}`
  const value = t(key)
  return value === key ? t('role.unknown') : value
})

const isAdmin = computed(() => role.value === 'ADMIN')
const isAdvisor = computed(() => role.value === 'SERVICE_ADVISOR')
const isTechnician = computed(() => role.value === 'TECHNICIAN')
const isCashier = computed(() => role.value === 'CASHIER')

const canManageCustomer = computed(() => isAdmin.value || isAdvisor.value)
const canManageVehicle = computed(() => isAdmin.value || isAdvisor.value)
const canCreateOrder = computed(() => isAdmin.value || isAdvisor.value)
const canRepairOperate = computed(() => isAdmin.value || isAdvisor.value || isTechnician.value)
const canSettle = computed(() => isAdmin.value || isCashier.value)
const canSeeSettlement = computed(() => isAdmin.value || isAdvisor.value || isCashier.value)
const canManageUsers = computed(() => isAdmin.value)

const editableRoles = computed(() => ['ADMIN', 'SERVICE_ADVISOR', 'TECHNICIAN', 'CASHIER'])

const orderTableTitle = computed(() => (isTechnician.value ? t('dashboard.table.myOrders') : t('dashboard.table.orders')))
const statusList = computed(() => dashboard.value.statusStats || [])

const roleCapabilities = computed(() => {
  const caps = [t('cap.orderRead'), t('cap.dashboardRead')]
  if (canManageCustomer.value) caps.push(t('cap.customerWrite'))
  if (canManageVehicle.value) caps.push(t('cap.vehicleWrite'))
  if (canCreateOrder.value) caps.push(t('cap.orderCreateAssign'))
  if (canRepairOperate.value) caps.push(t('cap.repairOperate'))
  if (canSettle.value) caps.push(t('cap.settle'))
  if (canSeeSettlement.value) caps.push(t('cap.settlementRead'))
  if (canManageUsers.value) caps.push(t('cap.userManage'))
  return caps
})

const filteredOrders = computed(() => {
  const keyword = orderKeyword.value.trim().toLowerCase()
  if (!keyword) return orders.value
  return orders.value.filter((item) => [item.id, item.orderNo, item.status, item.symptom, item.vehicleId, item.createdAt]
    .map((v) => String(v || '').toLowerCase())
    .some((v) => v.includes(keyword)))
})

const filteredSettlementRows = computed(() => {
  const keyword = settlementKeyword.value.trim().toLowerCase()
  if (!keyword) return settlementRows.value
  return settlementRows.value.filter((item) => [item.order_id, item.order_no, item.customer_name, item.plate_no, item.payment_method, item.total_amount, item.settled_at]
    .map((v) => String(v || '').toLowerCase())
    .some((v) => v.includes(keyword)))
})

const filteredCustomers = computed(() => {
  const keyword = customerKeyword.value.trim().toLowerCase()
  if (!keyword) return customers.value
  return customers.value.filter((item) => [item.id, item.name, item.phone, item.address, item.createdAt]
    .map((v) => String(v || '').toLowerCase())
    .some((v) => v.includes(keyword)))
})

const parseTokenPayload = (token) => {
  try {
    const payload = token.split('.')[1]
    const base64 = payload.replace(/-/g, '+').replace(/_/g, '/')
    const json = decodeURIComponent(
      atob(base64)
        .split('')
        .map((ch) => `%${(`00${ch.charCodeAt(0).toString(16)}`).slice(-2)}`)
        .join('')
    )
    return JSON.parse(json)
  } catch {
    return null
  }
}

const syncRoleDefaultIds = () => {
  const payload = parseTokenPayload(auth.token || '')
  const userId = payload?.userId
  if (!userId) return

  if (isAdvisor.value) orderForm.adviserId = Number(userId)
  if (isTechnician.value) {
    assignForm.technicianId = Number(userId)
    issueForm.operatorId = Number(userId)
  }
  if (isCashier.value) settleForm.operatorId = Number(userId)
}

const reloadAll = async () => {
  const tasks = [dashboardApi(), getOrdersApi()]
  if (canSeeSettlement.value) tasks.push(settlementViewApi())

  const [dbRes, orderRes, settlementRes] = await Promise.allSettled(tasks)
  if (dbRes.status === 'fulfilled') dashboard.value = dbRes.value
  if (orderRes.status === 'fulfilled') orders.value = orderRes.value
  if (canSeeSettlement.value && settlementRes?.status === 'fulfilled') settlementRows.value = settlementRes.value
  else settlementRows.value = []

  if (canManageCustomer.value) await loadCustomers()
  else customers.value = []
  if (canManageUsers.value) await loadUsers()
  else users.value = []
}

const loadCustomers = async () => {
  if (!canManageCustomer.value) {
    customers.value = []
    return
  }
  customersLoading.value = true
  try {
    customers.value = await getCustomersApi()
  } finally {
    customersLoading.value = false
  }
}

const loadUsers = async () => {
  if (!canManageUsers.value) {
    users.value = []
    return
  }
  usersLoading.value = true
  try {
    users.value = await getUsersApi()
  } finally {
    usersLoading.value = false
  }
}

const openCreateUserDialog = () => {
  userDialogMode.value = 'create'
  editingUserId.value = null
  userForm.username = ''
  userForm.password = ''
  userForm.fullName = ''
  userForm.role = editableRoles.value.includes('TECHNICIAN') ? 'TECHNICIAN' : editableRoles.value[0]
  userForm.status = 1
  userDialogVisible.value = true
}

const openEditUserDialog = (row) => {
  userDialogMode.value = 'edit'
  editingUserId.value = row.id
  userForm.username = row.username
  userForm.password = ''
  userForm.fullName = row.fullName
  userForm.role = row.role
  userForm.status = row.status
  userDialogVisible.value = true
}

const submitUser = async () => {
  if (userDialogMode.value === 'create') {
    await createUserApi({
      username: userForm.username,
      password: userForm.password,
      fullName: userForm.fullName,
      role: userForm.role,
      status: userForm.status
    })
    ElMessage.success(t('msg.userCreated'))
  } else {
    await updateUserApi(editingUserId.value, {
      fullName: userForm.fullName,
      role: userForm.role,
      status: userForm.status
    })
    ElMessage.success(t('msg.userUpdated'))
  }
  userDialogVisible.value = false
  await loadUsers()
}

const openResetPasswordDialog = (row) => {
  resetPwdUserId.value = row.id
  resetPwdForm.newPassword = ''
  resetPwdDialogVisible.value = true
}

const submitResetPassword = async () => {
  await resetUserPasswordApi(resetPwdUserId.value, { newPassword: resetPwdForm.newPassword })
  resetPwdDialogVisible.value = false
  ElMessage.success(t('msg.passwordReset'))
}

const roleLabel = (roleKey) => {
  const key = `role.${roleKey}`
  const value = t(key)
  return value === key ? roleKey : value
}

const resetCustomerForm = () => {
  customerForm.name = ''
  customerForm.phone = ''
  customerForm.address = ''
}

const openCreateCustomerDialog = () => {
  customerDialogMode.value = 'create'
  editingCustomerId.value = null
  resetCustomerForm()
  customerDialogVisible.value = true
}

const openEditCustomerDialog = (row) => {
  customerDialogMode.value = 'edit'
  editingCustomerId.value = row.id
  customerForm.name = row.name
  customerForm.phone = row.phone
  customerForm.address = row.address || ''
  customerDialogVisible.value = true
}

const submitCustomer = async () => {
  if (customerDialogMode.value === 'create') {
    await createCustomerApi(customerForm)
    ElMessage.success(t('msg.customerCreated'))
  } else {
    await updateCustomerApi(editingCustomerId.value, customerForm)
    ElMessage.success(t('msg.customerUpdated'))
  }
  customerDialogVisible.value = false
  await loadCustomers()
}

const confirmDeleteCustomer = async (row) => {
  try {
    await ElMessageBox.confirm(
      `${t('dashboard.customer.deleteConfirmText')} #${row.id} ${row.name}`,
      t('dashboard.customer.deleteConfirmTitle'),
      {
        type: 'warning',
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel')
      }
    )
    await deleteCustomerApi(row.id)
    ElMessage.success(t('msg.customerDeleted'))
    await loadCustomers()
  } catch {
    // user canceled
  }
}

const createVehicle = async () => {
  await createVehicleApi(vehicleForm)
  ElMessage.success(t('msg.vehicleCreated'))
}

const createOrder = async () => {
  const row = await createOrderApi(orderForm)
  assignForm.orderId = row.id
  itemForm.orderId = row.id
  issueForm.orderId = row.id
  statusForm.orderId = row.id
  settleForm.orderId = row.id
  ElMessage.success(`${t('msg.orderCreated')}: ${row.orderNo}`)
  await reloadAll()
}

const assign = async () => {
  await assignApi(assignForm)
  ElMessage.success(t('msg.assignSuccess'))
  await reloadAll()
}

const addItem = async () => {
  await addItemApi(itemForm)
  ElMessage.success(t('msg.itemAdded'))
}

const issuePart = async () => {
  await issuePartApi(issueForm)
  ElMessage.success(t('msg.issueSuccess'))
  await reloadAll()
}

const updateStatus = async () => {
  await updateStatusApi(statusForm)
  ElMessage.success(t('msg.statusUpdated'))
  await reloadAll()
}

const settle = async () => {
  await settleApi(settleForm)
  ElMessage.success(t('msg.settleSuccess'))
  await reloadAll()
}

const logout = () => {
  auth.clear()
  router.push('/login')
}

onMounted(async () => {
  syncRoleDefaultIds()
  await reloadAll()
})
</script>

<style scoped>
.dashboard-page {
  padding: 18px;
}

.dashboard-shell {
  max-width: 1520px;
  margin: 0 auto;
  display: grid;
  gap: 14px;
}

.hero-card {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  padding: 18px 20px;
  border-radius: 18px;
  border: 1px solid #dbe7ff;
  background: linear-gradient(140deg, #ffffff, #f5fbff 60%, #ecfeff);
  box-shadow: 0 14px 30px rgba(15, 23, 42, 0.06);
}

.hero-kicker {
  margin: 0;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #0f766e;
}

.hero-main h1 {
  margin: 6px 0 2px;
  font-size: 28px;
}

.hero-meta {
  margin: 0;
  color: #64748b;
  font-size: 14px;
}

.cap-grid {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.hero-actions {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 12px;
}

.kpi-card {
  border: 1px solid #e5ebf5;
  border-radius: 16px;
  background: #ffffff;
  padding: 14px 16px;
  min-height: 108px;
}

.kpi-accent {
  background: linear-gradient(150deg, #0f766e, #14b8a6);
  color: #f8fafc;
  border-color: transparent;
}

.kpi-card p {
  margin: 0;
  font-size: 13px;
  color: #64748b;
}

.kpi-accent p {
  color: #d1fae5;
}

.kpi-card strong {
  margin-top: 8px;
  display: block;
  font-size: 30px;
}

.status-pills {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.workspace-grid {
  display: grid;
  grid-template-columns: 370px minmax(0, 1fr);
  gap: 12px;
}

.workspace-left,
.workspace-right {
  min-width: 0;
}

.workspace-right {
  display: grid;
  gap: 12px;
}

.panel-card {
  border-radius: 16px;
  border: 1px solid #e2e8f0;
}

.panel-title {
  font-weight: 700;
  color: #0f172a;
}

.ops-collapse :deep(.el-collapse-item__header) {
  font-weight: 600;
  color: #0f172a;
}

.compact-form {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 10px;
}

.compact-form :deep(.el-form-item) {
  margin-bottom: 10px;
}

.compact-form > .el-button {
  grid-column: 1 / -1;
  justify-self: start;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  font-weight: 700;
  color: #0f172a;
}

.table-toolbar {
  display: flex;
  gap: 8px;
}

.table-search {
  width: 260px;
}

.table-search-block {
  width: 100%;
  margin-bottom: 10px;
}

@media (max-width: 1180px) {
  .workspace-grid {
    grid-template-columns: 1fr;
  }

  .hero-card {
    flex-direction: column;
  }

  .compact-form {
    grid-template-columns: 1fr;
  }

  .table-search {
    width: 200px;
  }
}

@media (max-width: 640px) {
  .dashboard-page {
    padding: 10px;
  }

  .hero-main h1 {
    font-size: 22px;
  }

  .table-header {
    flex-direction: column;
    align-items: stretch;
  }

  .table-search {
    width: 100%;
  }
}
</style>
