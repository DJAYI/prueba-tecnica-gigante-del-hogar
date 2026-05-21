import { useCallback, useEffect, useState } from 'react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { api, type Appointment, type Subscription } from '@/services/api'
import { Heart, Building2, ArrowLeft } from 'lucide-react'

export function QuotasPage() {
  const [subscriptions, setSubscriptions] = useState<Subscription[]>([])
  const [loadingSubs, setLoadingSubs] = useState(true)
  const [selectedLender, setSelectedLender] = useState<Subscription | null>(null)
  const [appointments, setAppointments] = useState<Appointment[]>([])
  const [loadingAppts, setLoadingAppts] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [requestingId, setRequestingId] = useState<number | null>(null)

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
    loadSubscriptions()
  }, [loadSubscriptions])

  const selectLender = async (lender: Subscription) => {
    setError('')
    setSuccess('')
    setSelectedLender(lender)
    setLoadingAppts(true)
    try {
      const data = await api.getLenderAppointments(lender.id)
      setAppointments(data)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Error al cargar citas')
    } finally {
      setLoadingAppts(false)
    }
  }

  const handleBack = () => {
    setSelectedLender(null)
    setAppointments([])
    setError('')
    setSuccess('')
  }

  const handleRequestQuota = async (appointmentId: number) => {
    setError('')
    setSuccess('')
    setRequestingId(appointmentId)
    try {
      await api.requestQuota(appointmentId)
      setSuccess('Cupo solicitado exitosamente')
      if (selectedLender) await selectLender(selectedLender)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Error al solicitar cupo')
    } finally {
      setRequestingId(null)
    }
  }

  if (selectedLender) {
    return (
      <div className="flex flex-col gap-6">
        <div className="flex items-center gap-3">
          <Button variant="ghost" size="sm" onClick={handleBack}>
            <ArrowLeft className="size-4" />
            Volver
          </Button>
          <div>
            <h1 className="text-2xl font-semibold">{selectedLender.name}</h1>
            <p className="text-muted-foreground">Citas disponibles</p>
          </div>
        </div>

        {error && <p className="text-sm text-destructive">{error}</p>}
        {success && <p className="text-sm text-green-600">{success}</p>}

        {loadingAppts ? (
          <div className="grid gap-3 md:grid-cols-2">
            {[1, 2].map((i) => (
              <Skeleton key={i} className="h-36" />
            ))}
          </div>
        ) : appointments.length === 0 ? (
          <p className="text-muted-foreground">No hay citas disponibles</p>
        ) : (
          <div className="grid gap-3 md:grid-cols-2">
            {appointments.map((appt) => (
              <Card key={appt.id}>
                <CardHeader>
                  <CardTitle className="text-base">{appt.description}</CardTitle>
                  <CardDescription>
                    Cupos disponibles: {appt.availableQuotas} de {appt.totalQuotas}
                  </CardDescription>
                </CardHeader>
                <CardContent>
                  <div className="mb-3">
                    <div className="mb-1 text-xs text-muted-foreground">Disponibilidad</div>
                    <div className="h-2 w-full rounded-full bg-secondary">
                      <div
                        className="h-2 rounded-full bg-primary transition-all"
                        style={{
                          width: `${appt.totalQuotas > 0 ? (appt.availableQuotas / appt.totalQuotas) * 100 : 0}%`,
                        }}
                      />
                    </div>
                  </div>
                  <Button
                    onClick={() => handleRequestQuota(appt.id)}
                    disabled={appt.availableQuotas === 0 || requestingId === appt.id}
                    size="sm"
                    className="w-full"
                  >
                    <Heart className="size-4" />
                    {requestingId === appt.id ? 'Solicitando...' : 'Solicitar Cupo'}
                  </Button>
                </CardContent>
              </Card>
            ))}
          </div>
        )}
      </div>
    )
  }

  return (
    <div className="flex flex-col gap-6">
      <div>
        <h1 className="text-2xl font-semibold">Solicitar Cupos</h1>
        <p className="text-muted-foreground">
          Selecciona un prestador para ver sus citas disponibles
        </p>
      </div>

      {error && <p className="text-sm text-destructive">{error}</p>}

      <div>
        <h2 className="text-lg font-semibold mb-3">Mis Prestadores</h2>
        {loadingSubs ? (
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {[1, 2, 3].map((i) => (
              <Skeleton key={i} className="h-20" />
            ))}
          </div>
        ) : subscriptions.length === 0 ? (
          <p className="text-muted-foreground">
            No estás suscrito a ningún prestador. Ve a Suscripciones para agregar prestadores.
          </p>
        ) : (
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {subscriptions.map((lender) => (
              <Card
                key={lender.id}
                className="cursor-pointer transition-colors hover:bg-muted/50"
                onClick={() => selectLender(lender)}
              >
                <CardHeader className="flex flex-row items-center justify-between pb-2">
                  <div className="flex items-center gap-2">
                    <Building2 className="size-4 text-muted-foreground shrink-0" />
                    <CardTitle className="text-sm font-medium">{lender.name}</CardTitle>
                  </div>
                </CardHeader>
                <CardContent>
                  <Button variant="outline" size="sm" className="w-full">
                    Ver citas disponibles
                  </Button>
                </CardContent>
              </Card>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
