import { useState, type FormEvent, type ChangeEvent } from 'react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { api } from '@/services/api'

export function AppointmentsPage() {
  const [totalQuotas, setTotalQuotas] = useState(10)
  const [description, setDescription] = useState('')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    setSuccess('')
    setLoading(true)
    try {
      await api.createAppointment(totalQuotas, description)
      setSuccess('Cita creada exitosamente')
      setDescription('')
      setTotalQuotas(10)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Error al crear cita')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex flex-col gap-6">
      <div>
        <h1 className="text-2xl font-semibold">Crear Cita</h1>
        <p className="text-muted-foreground">
          Crea una nueva cita con cupos disponibles para solicitantes
        </p>
      </div>

      <Card className="max-w-md">
        <CardHeader>
          <CardTitle>Nueva Cita</CardTitle>
          <CardDescription>Completa los datos de la cita</CardDescription>
        </CardHeader>
        <form onSubmit={handleSubmit}>
          <CardContent className="flex flex-col gap-4">
            <div className="flex flex-col gap-2">
              <Label htmlFor="description">Descripción</Label>
              <Input
                id="description"
                placeholder="Ej: Vacunación"
                value={description}
                    onChange={(e: ChangeEvent<HTMLInputElement>) => setDescription(e.target.value)}
                required
              />
            </div>
            <div className="flex flex-col gap-2">
              <Label htmlFor="quotas">Cupos Totales</Label>
              <Input
                id="quotas"
                type="number"
                min={1}
                value={totalQuotas}
                    onChange={(e: ChangeEvent<HTMLInputElement>) => setTotalQuotas(Number(e.target.value))}
                required
              />
            </div>
            {error && <p className="text-sm text-destructive">{error}</p>}
            {success && <p className="text-sm text-green-600">{success}</p>}
          </CardContent>
          <CardContent>
            <Button type="submit" disabled={loading}>
              {loading ? 'Creando...' : 'Crear Cita'}
            </Button>
          </CardContent>
        </form>
      </Card>
    </div>
  )
}
