import { useState, useEffect } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from './ui/card';
import { Users, UserCheck, AlertTriangle, Activity, TrendingUp, Calendar, Loader2 } from 'lucide-react';

interface DashboardStats {
  totalPatients: number;
  totalDoctors: number;
  activeAlerts: number;
  criticalAlerts: number;
  totalAppointments: number;
  monthlyGrowth: number;
}

export function AdminDashboard() {
  const [stats, setStats] = useState<DashboardStats>({
    totalPatients: 0,
    totalDoctors: 0,
    activeAlerts: 0,
    criticalAlerts: 0,
    totalAppointments: 0,
    monthlyGrowth: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchStats = async () => {
      try {
        setLoading(true);
        const response = await fetch('http://localhost:8082/api/dashboard/stats');
        if (!response.ok) {
          throw new Error('Erreur lors du chargement des statistiques');
        }
        const data = await response.json();
        setStats({
          totalPatients: data.totalPatients || 0,
          totalDoctors: data.totalDoctors || 0,
          activeAlerts: data.activeAlerts || 0,
          criticalAlerts: data.criticalAlerts || 0,
          totalAppointments: data.totalAppointments || 0,
          monthlyGrowth: data.monthlyGrowth || 0,
        });
        setError(null);
      } catch (err) {
        console.error('Error fetching dashboard stats:', err);
        setError('Impossible de charger les statistiques');
      } finally {
        setLoading(false);
      }
    };

    fetchStats();
    // Refresh every 30 seconds
    const interval = setInterval(fetchStats, 30000);
    return () => clearInterval(interval);
  }, []);

  const recentActivity = [
    { type: 'patient', action: 'Nouveau patient enregistré', name: 'Sophie Martin', time: 'Il y a 5 min' },
    { type: 'alert', action: 'Alerte critique', name: 'Ahmed Benali', time: 'Il y a 15 min' },
    { type: 'doctor', action: 'Médecin assigné', name: 'Dr. Hasna Ait Ben Brahim', time: 'Il y a 1h' },
    { type: 'patient', action: 'Profil mis à jour', name: 'Jean Lefebvre', time: 'Il y a 2h' },
  ];

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 className="h-8 w-8 animate-spin text-blue-600" />
        <span className="ml-2 text-slate-600">Chargement des statistiques...</span>
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-center">
          <AlertTriangle className="h-12 w-12 text-red-500 mx-auto mb-4" />
          <p className="text-red-600">{error}</p>
          <button
            onClick={() => window.location.reload()}
            className="mt-4 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
          >
            Réessayer
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6">

      {/* Statistics Cards */}
      <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3">
        <Card>
          <CardContent className="flex items-center gap-4 p-6">
            <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-blue-100">
              <Users className="h-6 w-6 text-blue-600" />
            </div>
            <div>
              <p className="text-slate-600">Patients totaux</p>
              <p className="text-2xl font-bold">{stats.totalPatients}</p>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="flex items-center gap-4 p-6">
            <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-green-100">
              <UserCheck className="h-6 w-6 text-green-600" />
            </div>
            <div>
              <p className="text-slate-600">Médecins actifs</p>
              <p className="text-2xl font-bold">{stats.totalDoctors}</p>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="flex items-center gap-4 p-6">
            <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-red-100">
              <AlertTriangle className="h-6 w-6 text-red-600" />
            </div>
            <div>
              <p className="text-slate-600">Alertes actives</p>
              <p className="text-2xl font-bold">{stats.activeAlerts}</p>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="flex items-center gap-4 p-6">
            <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-orange-100">
              <AlertTriangle className="h-6 w-6 text-orange-600" />
            </div>
            <div>
              <p className="text-slate-600">Alertes critiques</p>
              <p className="text-2xl font-bold">{stats.criticalAlerts}</p>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="flex items-center gap-4 p-6">
            <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-purple-100">
              <Calendar className="h-6 w-6 text-purple-600" />
            </div>
            <div>
              <p className="text-slate-600">Rendez-vous ce mois</p>
              <p className="text-2xl font-bold">{stats.totalAppointments}</p>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="flex items-center gap-4 p-6">
            <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-emerald-100">
              <TrendingUp className="h-6 w-6 text-emerald-600" />
            </div>
            <div>
              <p className="text-slate-600">Croissance mensuelle</p>
              <p className="text-2xl font-bold">+{stats.monthlyGrowth}%</p>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Recent Activity */}
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Activity className="h-5 w-5" />
            Activité récente
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            {recentActivity.map((activity, index) => (
              <div
                key={index}
                className="flex items-center gap-4 p-4 border rounded-lg hover:bg-slate-50"
              >
                <div
                  className={`flex h-10 w-10 items-center justify-center rounded-lg ${activity.type === 'patient'
                    ? 'bg-blue-100 text-blue-600'
                    : activity.type === 'alert'
                      ? 'bg-red-100 text-red-600'
                      : 'bg-green-100 text-green-600'
                    }`}
                >
                  {activity.type === 'patient' ? (
                    <Users className="h-5 w-5" />
                  ) : activity.type === 'alert' ? (
                    <AlertTriangle className="h-5 w-5" />
                  ) : (
                    <UserCheck className="h-5 w-5" />
                  )}
                </div>
                <div className="flex-1">
                  <p className="font-medium">{activity.action}</p>
                  <p className="text-slate-600">{activity.name}</p>
                </div>
                <p className="text-slate-500 text-sm">{activity.time}</p>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

