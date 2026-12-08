import { fireEvent, render, screen, within } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App.jsx'

afterEach(() => {
  vi.unstubAllGlobals()
  localStorage.clear()
  window.history.replaceState({}, '', '/overview')
})

describe('StockWise app shell', () => {
  function stubApi() {
    vi.stubGlobal('fetch', vi.fn((url) => Promise.resolve({
      ok: true,
      json: async () => url === '/api/dashboard'
        ? { productCount: 2, lowStockCount: 1, movementsToday: 3, lowStockItems: [], recentMovements: [] }
        : url === '/api/reports/sales'
          ? { salesToday: 1, unitsSoldToday: 2, totalSales: 1, totalUnitsSold: 2, topProducts: [] }
          : [],
    })))
  }

  it('shows the inventory overview and primary navigation', () => {
    localStorage.setItem('stockwise-session', JSON.stringify({ accessToken: 'test-token', email: 'owner@example.com' }))
    stubApi()
    render(<App />)

    expect(screen.getByRole('heading', { name: 'Inventory overview' })).toBeInTheDocument()
    expect(screen.getByRole('navigation', { name: 'Main navigation' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Products' })).toBeInTheDocument()
  })

  it('opens the product catalog from the navigation', async () => {
    localStorage.setItem('stockwise-session', JSON.stringify({ accessToken: 'test-token', email: 'owner@example.com' }))
    stubApi()
    render(<App />)

    const navigation = screen.getByRole('navigation', { name: 'Main navigation' })
    fireEvent.click(within(navigation).getByRole('button', { name: 'Products' }))

    expect(screen.getByRole('heading', { name: 'Products' })).toBeInTheDocument()
    expect(await screen.findByRole('heading', { name: 'Catalog' })).toBeInTheDocument()
    expect(await screen.findByText('Your catalog is empty')).toBeInTheDocument()
  })

  it('opens sales and loads the sales workspace', async () => {
    localStorage.setItem('stockwise-session', JSON.stringify({ accessToken: 'test-token', email: 'owner@example.com' }))
    stubApi()
    render(<App />)

    fireEvent.click(within(screen.getByRole('navigation', { name: 'Main navigation' })).getByRole('button', { name: 'Sales' }))

    expect(screen.getByRole('heading', { name: 'Sales' })).toBeInTheDocument()
    expect(await screen.findByRole('heading', { name: 'Recent sales' })).toBeInTheDocument()
  })

  it('opens reports and loads sales insights', async () => {
    localStorage.setItem('stockwise-session', JSON.stringify({ accessToken: 'test-token', email: 'owner@example.com' }))
    stubApi()
    render(<App />)

    fireEvent.click(within(screen.getByRole('navigation', { name: 'Main navigation' })).getByRole('button', { name: 'Reports' }))

    expect(screen.getByRole('heading', { name: 'Reports' })).toBeInTheDocument()
    expect(await screen.findByRole('heading', { name: 'Top products' })).toBeInTheDocument()
  })

  it('shows live dashboard metrics returned by the API', async () => {
    localStorage.setItem('stockwise-session', JSON.stringify({ accessToken: 'test-token', email: 'owner@example.com' }))
    stubApi()
    render(<App />)

    expect(await screen.findByText('At or below their reorder level')).toBeInTheDocument()
    expect(screen.getByText('3', { selector: '.metric-value' })).toBeInTheDocument()
  })

  it('shows login before authentication', () => {
    localStorage.clear()
    window.history.replaceState({}, '', '/login')
    render(<App />)
    expect(screen.getByRole('heading', { name: 'Welcome back' })).toBeInTheDocument()
  })
})
