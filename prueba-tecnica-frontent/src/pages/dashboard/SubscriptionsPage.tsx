import { useCallback, useEffect, useState } from 'react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { Separator } from '@/components/ui/separator'
import { api, type Lender, type Subscription } from '@/services/api'
import { Plus, Check, Building2 } from 'lucide-react'

export function SubscriptionsPage() {
  const [lenders, setLenders] = useState<Lender[]>([])
  const [subscriptions, setSubscriptions] = useState<Subscription[]>([])
  const [loadingLenders, setLoadingLenders] = useState(true)
  const [loadingSubs, setLoadingSubs] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [subscribingId, setSubscribingId] = useState<number | null>(null)

  const loadLenders = useCallback(async () => {
    try {
      const data = await api.getLenders()
      setLenders(data)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Error al cargar prestadores')
    } finally {
      setLoadingLenders(false)
    }
  }, [])

  const loadSubscriptions = useCallback(async () => {
    try {
      const data = await api.getSubscriptions()
      setSubscriptions(data)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Error al cargar suscripciones')
    } finally {
      setLoadingSubs(false)
    }
  }, [])

  useEffect(() => {
    loadLenders()
    loadSubscriptions()
  }, [loadLenders, loadSubscriptions])

  const handleSubscribe = async (lenderId: number) => {
    setError('')
    setSuccess('')
    setSubscribingId(lenderId)
    try {
      await api.subscribe(lenderId)
      const lender = lenders.find((l) => l.id === lenderId)
      setSuccess(`Suscrito a ${lender?.name || 'prestador'} exitosamente`)
      await loadSubscriptions()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Error al suscribirse')
    } finally {
      setSubscribingId(null)
    }
  }

  const isSubscribed = (lenderId: number) =>
    subscriptions.some((s) => s.id === lenderId)

  return (
    <div className="flex flex-col gap-6">
      <div>
        <h1 className="text-2xl font-semibold">Suscripciones</h1>
        <p className="text-muted-foreground">
          Encuentra y suscríbete a prestadores disponibles
        </p>
      </div>

      {error && <p className="text-sm text-destructive">{error}</p>}
      {success && <p className="text-sm text-green-600">{success}</p>}

      <div>
        <h2 className="text-lg font-semibold mb-3">Prestadores disponibles</h2>
        {loadingLenders ? (
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {[1, 2, 3].map((i) => (
              <Skeleton key={i} className="h-24" />
            ))}
          </div>
        ) : lenders.length === 0 ? (
          <p className="text-muted-foreground">No hay prestadores disponibles</p>
        ) : (
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {lenders.map((lender) => {
              const subscribed = isSubscribed(lender.id)
              return (
                <Card key={lender.id}>
                  <CardHeader className="flex flex-row items-start justify-between pb-2">
                    <div className="flex items-center gap-2">
                      <Building2 className="size-4 text-muted-foreground shrink-0" />
                      <CardTitle className="text-sm font-medium truncate">
                        {lender.name}
                      </CardTitle>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <Button
                      size="sm"
                      variant={subscribed ? 'secondary' : 'default'}
                      className="w-full"
                      disabled={subscribed || subscribingId === lender.id}
                      onClick={() => handleSubscribe(lender.id)}
                    >
                      {subscribed ? (
                        <>
                          <Check className="size-4" />
                          Suscrito
                        </>
                      ) : subscribingId === lender.id ? (
                        'Suscribiendo...'
                      ) : (
                        <>
                          <Plus className="size-4" />
                          Suscribirse
                        </>
                      )}
                    </Button>
                  </CardContent>
                </Card>
              )
            })}
          </div>
        )}
      </div>

      <Separator />

      <div>
        <h2 className="text-lg font-semibold mb-3">Mis Suscripciones</h2>
        {loadingSubs ? (
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {[1, 2].map((i) => (
              <Skeleton key={i} className="h-16" />
            ))}
          </div>
        ) : subscriptions.length === 0 ? (
          <p className="text-muted-foreground">No estás suscrito a ningún prestador</p>
        ) : (
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {subscriptions.map((sub) => (
              <Card key={sub.id}>
                <CardHeader className="pb-2">
                  <CardTitle className="text-sm font-medium">{sub.name}</CardTitle>
                  <CardDescription>Prestador suscrito</CardDescription>
                </CardHeader>
              </Card>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
