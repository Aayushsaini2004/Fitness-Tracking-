import { useState, useEffect } from 'react'
import axios from 'axios'
import { useAuth } from '../context/AuthContext'
import { Activity as ActivityIcon, LogOut, Plus, Flame, Clock, Calendar, Zap, RefreshCw } from 'lucide-react'

export default function Dashboard() {
  const { user, logout } = useAuth()
  const [activities, setActivities] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [recommendations, setRecommendations] = useState({})
  
  // Form state
  const [showForm, setShowForm] = useState(false)
  const [newActivity, setNewActivity] = useState({
    type: 'RUNNING',
    duration: '',
    caloriesBurned: '',
    additionalMetrics: {}
  })

  const activityTypes = [
    'RUNNING', 'WALKING', 'CYCLING', 'SWIMMING', 
    'WEIGHT_TRAINING', 'YOGA', 'HIIT', 'CARDIO', 'STRETCHING', 'OTHER'
  ]

  const fetchActivities = async () => {
    try {
      // Because we set x-user in AuthContext, it's sent automatically
      const response = await axios.get('/api/activities/')
      setActivities(response.data)
      setLoading(false)
    } catch (err) {
      console.error(err)
      setError('Failed to fetch activities')
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchActivities()
  }, [])

  const handleInputChange = (e) => {
    setNewActivity({
      ...newActivity,
      [e.target.name]: e.target.value
    })
  }

  const handleAddActivity = async (e) => {
    e.preventDefault()
    try {
      const payload = {
        ...newActivity,
        duration: parseInt(newActivity.duration),
        caloriesBurned: parseInt(newActivity.caloriesBurned),
        user: user.id
      }
      
      await axios.post('/api/activities/', payload)
      setShowForm(false)
      setNewActivity({ type: 'RUNNING', duration: '', caloriesBurned: '', additionalMetrics: {} })
      fetchActivities() // Refresh list
    } catch (err) {
      setError('Failed to add activity')
    }
  }

  const fetchRecommendation = async (activityId) => {
    try {
      const response = await axios.get(`/api/recommendation/activity/${activityId}`)
      if (response.data && response.data.length > 0) {
        setRecommendations(prev => ({
          ...prev,
          [activityId]: response.data[0]
        }))
      } else {
        // If no recommendation exists, simulate generating one
        generateMockRecommendation(activityId)
      }
    } catch (err) {
      console.error('Failed to fetch recommendation', err)
    }
  }

  const generateMockRecommendation = async (activityId) => {
    try {
      const mockReq = {
        activity: activityId,
        user: user.id,
        type: 'AI_INSIGHT',
        recommendation: 'Great job! Keep increasing your duration by 10% each week.',
        improvements: ['Pacing', 'Hydration'],
        suggestions: ['Try adding interval training next time'],
        safety: ['Warm up for at least 5 minutes before starting']
      }
      
      const response = await axios.post('/api/recommendation/generate', mockReq)
      setRecommendations(prev => ({
        ...prev,
        [activityId]: response.data
      }))
    } catch (err) {
      console.error('Failed to generate recommendation', err)
    }
  }

  const getActivityIcon = (type) => {
    switch(type) {
      case 'RUNNING': return <ActivityIcon />
      case 'YOGA': return <RefreshCw />
      case 'WEIGHT_TRAINING': return <Zap />
      default: return <ActivityIcon />
    }
  }

  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
      <nav className="glass-panel navbar" style={{ borderRadius: '0 0 16px 16px', borderTop: 'none', margin: 0, borderLeft: 'none', borderRight: 'none' }}>
        <div className="nav-brand">
          <ActivityIcon size={32} />
          <span>FitTrack Pro</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem' }}>
          <span style={{ color: '#cbd5e1' }}>Hello, {user?.firstName}</span>
          <button onClick={logout} className="btn-logout">
            <LogOut size={18} />
            Logout
          </button>
        </div>
      </nav>

      <div className="container" style={{ flexGrow: 1, marginTop: '2rem' }}>
        {error && <div className="error-message">{error}</div>}

        <div className="dashboard-grid">
          {/* Left Column - Add Activity */}
          <div>
            <div className="glass-panel" style={{ position: 'sticky', top: '2rem' }}>
              <div className="panel-header">
                <Plus size={20} color="#38bdf8" />
                Track New Activity
              </div>
              <div className="panel-content">
                <form onSubmit={handleAddActivity}>
                  <div className="form-group">
                    <label className="form-label">Activity Type</label>
                    <select 
                      name="type" 
                      className="form-input"
                      value={newActivity.type}
                      onChange={handleInputChange}
                    >
                      {activityTypes.map(t => (
                        <option key={t} value={t}>{t.replace('_', ' ')}</option>
                      ))}
                    </select>
                  </div>
                  
                  <div className="form-group">
                    <label className="form-label">Duration (minutes)</label>
                    <input
                      type="number"
                      name="duration"
                      className="form-input"
                      value={newActivity.duration}
                      onChange={handleInputChange}
                      required
                      min="1"
                    />
                  </div>
                  
                  <div className="form-group">
                    <label className="form-label">Calories Burned</label>
                    <input
                      type="number"
                      name="caloriesBurned"
                      className="form-input"
                      value={newActivity.caloriesBurned}
                      onChange={handleInputChange}
                      required
                      min="1"
                    />
                  </div>
                  
                  <button type="submit" className="btn btn-primary">
                    <Plus size={20} />
                    Save Activity
                  </button>
                </form>
              </div>
            </div>
          </div>

          {/* Right Column - Activity History */}
          <div>
            <div className="glass-panel" style={{ minHeight: '500px' }}>
              <div className="panel-header">
                <Calendar size={20} color="#ec4899" />
                Your Recent Activities
              </div>
              <div className="panel-content">
                {loading ? (
                  <div style={{ textAlign: 'center', padding: '2rem', color: '#94a3b8' }}>Loading activities...</div>
                ) : activities.length === 0 ? (
                  <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>
                    <ActivityIcon size={48} style={{ opacity: 0.5, margin: '0 auto 1rem' }} />
                    <p>No activities tracked yet. Add your first one!</p>
                  </div>
                ) : (
                  activities.map(activity => (
                    <div key={activity.id} style={{ marginBottom: '1rem' }}>
                      <div className="activity-card">
                        <div style={{ display: 'flex', alignItems: 'center' }}>
                          <div className="activity-icon">
                            {getActivityIcon(activity.type)}
                          </div>
                          <div className="activity-info">
                            <div className="activity-title">{activity.type.replace('_', ' ').toLowerCase()}</div>
                            <div className="activity-meta">
                              <span style={{ display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                                <Clock size={14} /> {activity.duration} min
                              </span>
                              <span style={{ display: 'flex', alignItems: 'center', gap: '0.25rem', color: '#f472b6' }}>
                                <Flame size={14} /> {activity.caloriesBurned} kcal
                              </span>
                            </div>
                            <div style={{ fontSize: '0.75rem', color: '#64748b', marginTop: '0.25rem' }}>
                              {new Date(activity.startTime).toLocaleString()}
                            </div>
                          </div>
                        </div>
                        
                        <div>
                          {!recommendations[activity.id] ? (
                            <button 
                              className="recommendation-btn"
                              onClick={() => fetchRecommendation(activity.id)}
                            >
                              <Zap size={14} style={{ display: 'inline', marginRight: '4px', verticalAlign: 'middle' }} />
                              Get AI Insights
                            </button>
                          ) : (
                            <span style={{ fontSize: '0.875rem', color: '#10b981', display: 'flex', alignItems: 'center', gap: '4px' }}>
                              <Zap size={14} />
                              Insight Generated
                            </span>
                          )}
                        </div>
                      </div>
                      
                      {/* Expanded Recommendation View */}
                      {recommendations[activity.id] && (
                        <div className="recommendation-card">
                          <h4>AI Coach Insight</h4>
                          <p style={{ fontSize: '0.875rem', color: '#e2e8f0' }}>{recommendations[activity.id].recommendation}</p>
                          
                          <div style={{ display: 'flex', gap: '2rem', marginTop: '1rem' }}>
                            {recommendations[activity.id].suggestions?.length > 0 && (
                              <div style={{ flex: 1 }}>
                                <h5 style={{ color: '#94a3b8', fontSize: '0.75rem', textTransform: 'uppercase' }}>Suggestions</h5>
                                <ul>
                                  {recommendations[activity.id].suggestions.map((s, i) => <li key={i}>{s}</li>)}
                                </ul>
                              </div>
                            )}
                            
                            {recommendations[activity.id].safety?.length > 0 && (
                              <div style={{ flex: 1 }}>
                                <h5 style={{ color: '#94a3b8', fontSize: '0.75rem', textTransform: 'uppercase' }}>Safety Notes</h5>
                                <ul>
                                  {recommendations[activity.id].safety.map((s, i) => <li key={i}>{s}</li>)}
                                </ul>
                              </div>
                            )}
                          </div>
                        </div>
                      )}
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
