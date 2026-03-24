import { createRouter, createWebHistory } from 'vue-router'
import BasicLayout from '../layouts/BasicLayout.vue'

const routes = [
    {
        path: '/',
        component: BasicLayout,
        redirect: '/convert',
        children: [
            {
                path: 'convert',
                name: 'Convert',
                component: () => import('../views/ConvertPage.vue'),
                meta: { title: '模板转换' }
            },
            {
                path: 'versions',
                name: 'Versions',
                component: () => import('../views/VersionManage.vue'),
                meta: { title: '版本管理' }
            },
            {
                path: 'version-mappings',
                name: 'VersionMappings',
                component: () => import('../views/VersionMappingManage.vue'),
                meta: { title: '版本映射管理' }
            },
            {
                path: 'type-mappings',
                name: 'TypeMappings',
                component: () => import('../views/TypeMappingManage.vue'),
                meta: { title: '类型映射管理' }
            },
            {
                path: 'global-type-replacements',
                name: 'GlobalTypeReplacements',
                component: () => import('../views/GlobalTypeReplacementManage.vue'),
                meta: { title: '全局类型替换' }
            },
            {
                path: 'nesting-rules',
                name: 'NestingRules',
                component: () => import('../views/NestingRuleManage.vue'),
                meta: { title: '嵌套规则管理' }
            },
            {
                path: 'block-injections',
                name: 'BlockInjections',
                component: () => import('../views/BlockInjectionManage.vue'),
                meta: { title: 'Block 注入管理' }
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router
