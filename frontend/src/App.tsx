import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react'
import './App.css'

type Candidate = {
  id: string
  fullName: string
  specialization: string
  experienceYears: number
  level: string
  skills: string[]
  email: string
  phone: string
  about: string
  vacancyId: string | null
}

type Vacancy = {
  id: string
  title: string
  specialization: string
  description: string
  skills: string[]
  minExperienceYears: number
  requiredLevel: string
}

type Page = 'overview' | 'candidates' | 'vacancies'
type Modal = 'candidate' | 'vacancy' | null

async function apiRequest<T>(url: string, options?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options?.headers,
    },
  })

  const text = await response.text()

  if (!response.ok) {
    throw new Error(text || `Ошибка сервера: ${response.status}`)
  }

  return text ? JSON.parse(text) as T : undefined as T
}

function initials(name: string) {
  return name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0].toUpperCase())
    .join('')
}

function App() {
  const [page, setPage] = useState<Page>('overview')
  const [modal, setModal] = useState<Modal>(null)

  const [candidates, setCandidates] = useState<Candidate[]>([])
  const [vacancies, setVacancies] = useState<Vacancy[]>([])

  const [loading, setLoading] = useState(true)
  const [apiStatus, setApiStatus] = useState<'checking' | 'connected' | 'error'>('checking')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [editingCandidateId, setEditingCandidateId] = useState<string | null>(null)
  const [editingVacancyId, setEditingVacancyId] = useState<string | null>(null)
  const [search, setSearch] = useState('')

  const [candidateDraft, setCandidateDraft] = useState({
    fullName: '',
    specialization: '',
    experienceYears: '0',
    level: 'Junior',
    skills: '',
    email: '',
    phone: '',
    about: '',
    vacancyId: '',
  })

  const [vacancyDraft, setVacancyDraft] = useState({
    title: '',
    specialization: '',
    description: '',
    skills: '',
    minExperienceYears: '0',
    requiredLevel: 'Junior',
  })

  const refreshData = useCallback(async () => {
    setLoading(true)
    setApiStatus('checking')
    setError('')

    try {
      const [candidateData, vacancyData] = await Promise.all([
        apiRequest<Candidate[]>('/api/candidates'),
        apiRequest<Vacancy[]>('/api/vacancies'),
      ])

      setCandidates(candidateData)
      setVacancies(vacancyData)
      setApiStatus('connected')
    } catch (err) {
      setApiStatus('error')
      setError(err instanceof Error ? err.message : 'Не удалось загрузить данные')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void refreshData()
  }, [refreshData])

  const filteredCandidates = useMemo(() => {
    const query = search.trim().toLowerCase()

    if (!query) return candidates

    return candidates.filter((candidate) =>
      [
        candidate.fullName,
        candidate.specialization,
        candidate.level,
        candidate.email,
        ...(candidate.skills || []),
      ].some((value) => value?.toLowerCase().includes(query)),
    )
  }, [candidates, search])

  const filteredVacancies = useMemo(() => {
    const query = search.trim().toLowerCase()

    if (!query) return vacancies

    return vacancies.filter((vacancy) =>
      [
        vacancy.title,
        vacancy.specialization,
        vacancy.requiredLevel,
        ...(vacancy.skills || []),
      ].some((value) => value?.toLowerCase().includes(query)),
    )
  }, [vacancies, search])

  const assignedCount = candidates.filter((candidate) => candidate.vacancyId).length
  const unassignedCount = candidates.length - assignedCount

  const pageTitle = {
    overview: 'Обзор',
    candidates: 'Кандидаты',
    vacancies: 'Вакансии',
  }[page]

  async function createCandidate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const isEditing = editingCandidateId !== null

    try {
      await apiRequest<Candidate>(
        isEditing ? `/api/candidates/${editingCandidateId}` : '/api/candidates',
        {
          method: isEditing ? 'PUT' : 'POST',
          body: JSON.stringify({
            ...candidateDraft,
            experienceYears: Number(candidateDraft.experienceYears),
            skills: candidateDraft.skills.split(',').map((skill) => skill.trim()).filter(Boolean),
            vacancyId: candidateDraft.vacancyId || null,
          }),
        },
      )

      setModal(null)
      setEditingCandidateId(null)
      setCandidateDraft({
        fullName: '',
        specialization: '',
        experienceYears: '0',
        level: 'Junior',
        skills: '',
        email: '',
        phone: '',
        about: '',
        vacancyId: '',
      })

      setNotice(isEditing ? 'Изменения кандидата сохранены' : 'Кандидат успешно добавлен')
      await refreshData()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Не удалось сохранить кандидата')
    }
  }

  function openNewCandidate() {
    setEditingCandidateId(null)
    setCandidateDraft({
      fullName: '',
      specialization: '',
      experienceYears: '0',
      level: 'Junior',
      skills: '',
      email: '',
      phone: '',
      about: '',
      vacancyId: '',
    })
    setModal('candidate')
    setError('')
  }

  function openCandidateEdit(candidate: Candidate) {
    setEditingCandidateId(candidate.id)
    setCandidateDraft({
      fullName: candidate.fullName,
      specialization: candidate.specialization,
      experienceYears: String(candidate.experienceYears),
      level: candidate.level,
      skills: (candidate.skills || []).join(', '),
      email: candidate.email,
      phone: candidate.phone,
      about: candidate.about || '',
      vacancyId: candidate.vacancyId || '',
    })
    setModal('candidate')
    setError('')
  }

  async function deleteCandidate(candidate: Candidate) {
    const confirmed = window.confirm(
      `Удалить кандидата «${candidate.fullName}»? Это действие нельзя отменить.`,
    )
    if (!confirmed) return

    try {
      await apiRequest<void>(`/api/candidates/${candidate.id}`, {
        method: 'DELETE',
      })
      setNotice(`Кандидат «${candidate.fullName}» удалён`)
      await refreshData()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Не удалось удалить кандидата')
    }
  }

  async function createVacancy(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const isEditing = editingVacancyId !== null

    try {
      await apiRequest<Vacancy>(
        isEditing ? `/api/vacancies/${editingVacancyId}` : '/api/vacancies',
        {
          method: isEditing ? 'PUT' : 'POST',
          body: JSON.stringify({
            ...vacancyDraft,
            minExperienceYears: Number(vacancyDraft.minExperienceYears),
            skills: vacancyDraft.skills.split(',').map((skill) => skill.trim()).filter(Boolean),
          }),
        },
      )

      setModal(null)
      setEditingVacancyId(null)
      setVacancyDraft({
        title: '',
        specialization: '',
        description: '',
        skills: '',
        minExperienceYears: '0',
        requiredLevel: 'Junior',
      })

      setNotice(isEditing ? 'Изменения вакансии сохранены' : 'Вакансия успешно добавлена')
      await refreshData()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Не удалось сохранить вакансию')
    }
  }

  function openNewVacancy() {
    setEditingVacancyId(null)
    setVacancyDraft({
      title: '',
      specialization: '',
      description: '',
      skills: '',
      minExperienceYears: '0',
      requiredLevel: 'Junior',
    })
    setModal('vacancy')
    setError('')
  }

  function openVacancyEdit(vacancy: Vacancy) {
    setEditingVacancyId(vacancy.id)
    setVacancyDraft({
      title: vacancy.title,
      specialization: vacancy.specialization,
      description: vacancy.description,
      skills: (vacancy.skills || []).join(', '),
      minExperienceYears: String(vacancy.minExperienceYears),
      requiredLevel: vacancy.requiredLevel,
    })
    setModal('vacancy')
    setError('')
  }

  async function deleteVacancy(vacancy: Vacancy) {
    const confirmed = window.confirm(
      `Удалить вакансию «${vacancy.title}»? Связанные кандидаты останутся в базе, но будут отвязаны от этой вакансии.`,
    )
    if (!confirmed) return

    try {
      await apiRequest<void>(`/api/vacancies/${vacancy.id}`, {
        method: 'DELETE',
      })
      setNotice(`Вакансия «${vacancy.title}» удалена`)
      await refreshData()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Не удалось удалить вакансию')
    }
  }

  function openPage(nextPage: Page) {
    setPage(nextPage)
    setSearch('')
    setNotice('')
    setError('')
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">F</div>
          <div>
            <div className="brand-name">findly</div>
            <div className="brand-caption">RECRUITMENT SPACE</div>
          </div>
        </div>

        <div className="nav-label">РАБОЧЕЕ ПРОСТРАНСТВО</div>

        <nav className="navigation">
          <button
            className={`nav-item ${page === 'overview' ? 'active' : ''}`}
            onClick={() => openPage('overview')}
          >
            <span className="nav-icon">⌂</span>
            Обзор
          </button>

          <button
            className={`nav-item ${page === 'candidates' ? 'active' : ''}`}
            onClick={() => openPage('candidates')}
          >
            <span className="nav-icon">♙</span>
            Кандидаты
            <span className="nav-count">{candidates.length}</span>
          </button>

          <button
            className={`nav-item ${page === 'vacancies' ? 'active' : ''}`}
            onClick={() => openPage('vacancies')}
          >
            <span className="nav-icon">▤</span>
            Вакансии
            <span className="nav-count">{vacancies.length}</span>
          </button>
        </nav>

        <div className="sidebar-bottom">
          <div className="connection-card">
            <div className="connection-title">
              <span className={`status-dot ${apiStatus}`} />
              {apiStatus === 'connected'
                ? 'Система подключена'
                : apiStatus === 'error'
                  ? 'Нет соединения'
                  : 'Проверка соединения'}
            </div>
            <div className="connection-caption">API Gateway · localhost:8080</div>
          </div>

          <div className="profile">
            <div className="profile-avatar">HR</div>
            <div>
              <div className="profile-name">Команда Findly</div>
              <div className="profile-role">Рекрутинговый отдел</div>
            </div>
          </div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="breadcrumbs">Findly <span>/</span> {pageTitle}</div>

          <div className="topbar-right">
            <span className="topbar-caption">Рабочее пространство</span>
            <button className="refresh-button" onClick={() => void refreshData()} title="Обновить данные">
              ↻
            </button>
            <div className="topbar-avatar">HR</div>
          </div>
        </header>

        <div className="content">
          <section className="page-heading">
            <div>
              <div className="eyebrow">FINDLY · RECRUITMENT PLATFORM</div>
              <h1>{pageTitle}</h1>
              <p>
                {page === 'overview'
                  ? 'Всё самое важное о вашем подборе персонала — в одном месте.'
                  : page === 'candidates'
                    ? 'Управляйте базой кандидатов и находите нужных специалистов.'
                    : 'Следите за открытыми позициями и требованиями к специалистам.'}
              </p>
            </div>

            <button
              className="primary-button"
              onClick={() => {
                if (page === 'vacancies') openNewVacancy()
                else openNewCandidate()
              }}
            >
              <span>＋</span>
              {page === 'vacancies' ? 'Добавить вакансию' : 'Добавить кандидата'}
            </button>
          </section>

          {notice && (
            <div className="notice">
              <span>✓</span> {notice}
              <button onClick={() => setNotice('')}>×</button>
            </div>
          )}

          {error && (
            <div className="error-banner">
              <strong>Не удалось выполнить запрос.</strong>
              <span>{error}</span>
              <button onClick={() => void refreshData()}>Повторить</button>
            </div>
          )}

          {page === 'overview' && (
            <>
              <section className="stats-grid">
                <div className="stat-card">
                  <div className="stat-top">
                    <span className="stat-label">Всего кандидатов</span>
                    <span className="stat-icon purple">♙</span>
                  </div>
                  <div className="stat-value">{loading ? '—' : candidates.length}</div>
                  <div className="stat-foot">Профили в базе Findly</div>
                </div>

                <div className="stat-card">
                  <div className="stat-top">
                    <span className="stat-label">Активные вакансии</span>
                    <span className="stat-icon blue">▤</span>
                  </div>
                  <div className="stat-value">{loading ? '—' : vacancies.length}</div>
                  <div className="stat-foot">Позиции в системе</div>
                </div>

                <div className="stat-card">
                  <div className="stat-top">
                    <span className="stat-label">Кандидаты с назначением</span>
                    <span className="stat-icon green">↗</span>
                  </div>
                  <div className="stat-value">{loading ? '—' : assignedCount}</div>
                  <div className="stat-foot">Привязаны к вакансии</div>
                </div>
              </section>

              <section className="dashboard-grid">
                <div className="panel candidates-panel">
                  <div className="panel-heading">
                    <div>
                      <h2>Последние кандидаты</h2>
                      <p>Кандидаты из вашей базы данных</p>
                    </div>
                    <button className="text-button" onClick={() => openPage('candidates')}>
                      Все кандидаты →
                    </button>
                  </div>

                  {loading ? (
                    <div className="empty-state">Загружаем кандидатов...</div>
                  ) : candidates.length === 0 ? (
                    <div className="empty-state">
                      <div className="empty-icon">♙</div>
                      <strong>Пока нет кандидатов</strong>
                      <span>Добавьте первого кандидата в систему.</span>
                    </div>
                  ) : (
                    <div className="table-wrap">
                      <table>
                        <thead>
                          <tr>
                            <th>КАНДИДАТ</th>
                            <th>СПЕЦИАЛИЗАЦИЯ</th>
                            <th>ОПЫТ</th>
                            <th>УРОВЕНЬ</th>
                          </tr>
                        </thead>
                        <tbody>
                          {candidates.slice(0, 5).map((candidate) => (
                            <tr key={candidate.id}>
                              <td>
                                <div className="person-cell">
                                  <div className="person-avatar">{initials(candidate.fullName)}</div>
                                  <div>
                                    <strong>{candidate.fullName}</strong>
                                    <span>{candidate.email}</span>
                                  </div>
                                </div>
                              </td>
                              <td>{candidate.specialization}</td>
                              <td>{candidate.experienceYears} лет</td>
                              <td><span className={`level-badge ${candidate.level.toLowerCase()}`}>{candidate.level}</span></td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>

                <div className="panel overview-side">
                  <div className="panel-heading">
                    <div>
                      <h2>Состояние базы</h2>
                      <p>Текущая структура кандидатов</p>
                    </div>
                  </div>

                  <div className="mini-stat">
                    <div className="mini-stat-icon green">✓</div>
                    <div>
                      <strong>{unassignedCount}</strong>
                      <span>Без назначения</span>
                    </div>
                  </div>

                  <div className="mini-stat">
                    <div className="mini-stat-icon blue">↗</div>
                    <div>
                      <strong>{assignedCount}</strong>
                      <span>Назначены на вакансию</span>
                    </div>
                  </div>

                  <div className="side-divider" />

                  <div className="system-status">
                    <span className={`status-dot ${apiStatus}`} />
                    <div>
                      <strong>Backend Findly</strong>
                      <span>
                        {apiStatus === 'connected'
                          ? 'API отвечает и передаёт данные'
                          : apiStatus === 'error'
                            ? 'Проверьте запуск Docker Compose'
                            : 'Подключение к сервисам'}
                      </span>
                    </div>
                  </div>
                </div>
              </section>

              <section className="panel vacancies-preview">
                <div className="panel-heading">
                  <div>
                    <h2>Вакансии</h2>
                    <p>Открытые позиции в системе</p>
                  </div>
                  <button className="text-button" onClick={() => openPage('vacancies')}>
                    Все вакансии →
                  </button>
                </div>

                {loading ? (
                  <div className="empty-state">Загружаем вакансии...</div>
                ) : vacancies.length === 0 ? (
                  <div className="empty-state">Пока нет вакансий. Добавьте первую позицию.</div>
                ) : (
                  <div className="vacancy-preview-grid">
                    {vacancies.slice(0, 3).map((vacancy) => (
                      <div className="vacancy-preview-card" key={vacancy.id}>
                        <div className="vacancy-symbol">▤</div>
                        <div>
                          <strong>{vacancy.title}</strong>
                          <span>{vacancy.specialization}</span>
                        </div>
                        <span className="level-badge">{vacancy.requiredLevel}</span>
                      </div>
                    ))}
                  </div>
                )}
              </section>
            </>
          )}

          {page === 'candidates' && (
            <section className="panel list-panel">
              <div className="panel-heading list-heading">
                <div>
                  <h2>База кандидатов</h2>
                  <p>{candidates.length} профилей в системе</p>
                </div>

                <div className="list-actions">
                  <div className="search-box">
                    <span>⌕</span>
                    <input
                      value={search}
                      onChange={(event) => setSearch(event.target.value)}
                      placeholder="Поиск по имени, навыкам..."
                    />
                  </div>
                  <button className="secondary-button" onClick={() => void refreshData()}>↻ Обновить</button>
                </div>
              </div>

              {loading ? (
                <div className="empty-state">Загружаем кандидатов...</div>
              ) : filteredCandidates.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-icon">♙</div>
                  <strong>Кандидаты не найдены</strong>
                  <span>Попробуйте изменить поисковый запрос или добавьте нового кандидата.</span>
                </div>
              ) : (
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>КАНДИДАТ</th>
                        <th>СПЕЦИАЛИЗАЦИЯ</th>
                        <th>НАВЫКИ</th>
                        <th>ОПЫТ</th>
                        <th>УРОВЕНЬ</th>
                        <th>НАЗНАЧЕНИЕ</th>
                        <th>ДЕЙСТВИЯ</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredCandidates.map((candidate) => (
                        <tr key={candidate.id}>
                          <td>
                            <div className="person-cell">
                              <div className="person-avatar">{initials(candidate.fullName)}</div>
                              <div>
                                <strong>{candidate.fullName}</strong>
                                <span>{candidate.email}</span>
                              </div>
                            </div>
                          </td>
                          <td>{candidate.specialization}</td>
                          <td>
                            <div className="skill-list">
                              {(candidate.skills || []).slice(0, 3).map((skill) => (
                                <span className="skill-tag" key={skill}>{skill}</span>
                              ))}
                            </div>
                          </td>
                          <td>{candidate.experienceYears} лет</td>
                          <td><span className={`level-badge ${candidate.level.toLowerCase()}`}>{candidate.level}</span></td>
                          <td>{candidate.vacancyId ? 'Назначен' : 'Свободен'}</td>
                          <td>
                            <div className="row-actions">
                              <button className="row-action edit" onClick={() => openCandidateEdit(candidate)}>
                                Изменить
                              </button>
                              <button className="row-action delete" onClick={() => void deleteCandidate(candidate)}>
                                Удалить
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>
          )}

          {page === 'vacancies' && (
            <section className="panel list-panel">
              <div className="panel-heading list-heading">
                <div>
                  <h2>Все вакансии</h2>
                  <p>{vacancies.length} позиций в системе</p>
                </div>

                <div className="list-actions">
                  <div className="search-box">
                    <span>⌕</span>
                    <input
                      value={search}
                      onChange={(event) => setSearch(event.target.value)}
                      placeholder="Поиск вакансий..."
                    />
                  </div>
                  <button className="secondary-button" onClick={() => void refreshData()}>↻ Обновить</button>
                </div>
              </div>

              {loading ? (
                <div className="empty-state">Загружаем вакансии...</div>
              ) : filteredVacancies.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-icon">▤</div>
                  <strong>Вакансии не найдены</strong>
                  <span>Создайте первую вакансию или измените поиск.</span>
                </div>
              ) : (
                <div className="vacancy-list">
                  {filteredVacancies.map((vacancy) => (
                    <article className="vacancy-card" key={vacancy.id}>
                      <div className="vacancy-card-icon">▤</div>
                      <div className="vacancy-card-main">
                        <div className="vacancy-card-title">
                          <h3>{vacancy.title}</h3>
                          <span className={`level-badge ${vacancy.requiredLevel.toLowerCase()}`}>
                            {vacancy.requiredLevel}
                          </span>
                        </div>
                        <p>{vacancy.specialization}</p>
                        <div className="vacancy-description">{vacancy.description}</div>
                        <div className="skill-list">
                          {(vacancy.skills || []).map((skill) => (
                            <span className="skill-tag" key={skill}>{skill}</span>
                          ))}
                        </div>
                        <div className="vacancy-meta">
                          Минимальный опыт: {vacancy.minExperienceYears} лет
                        </div>
                        <div className="row-actions vacancy-card-actions">
                          <button className="row-action edit" onClick={() => openVacancyEdit(vacancy)}>
                            Изменить
                          </button>
                          <button className="row-action delete" onClick={() => void deleteVacancy(vacancy)}>
                            Удалить
                          </button>
                        </div>
                      </div>
                    </article>
                  ))}
                </div>
              )}
            </section>
          )}

          <footer className="footer">
            <span>© 2026 Findly</span>
            <span>Recruitment management platform</span>
            <span>Built with React + Spring Boot</span>
          </footer>
        </div>
      </main>

      {modal && (
        <div className="modal-backdrop" onMouseDown={(event) => {
          if (event.target === event.currentTarget) setModal(null)
        }}>
          <div className="modal">
            <div className="modal-heading">
              <div>
                <div className="eyebrow">FINDLY · NEW ENTRY</div>
                <h2>{modal === 'candidate'
                  ? (editingCandidateId ? 'Редактировать кандидата' : 'Новый кандидат')
                  : (editingVacancyId ? 'Редактировать вакансию' : 'Новая вакансия')}</h2>
              </div>
              <button className="close-button" onClick={() => setModal(null)}>×</button>
            </div>

            {modal === 'candidate' && (
              <form className="entry-form" onSubmit={createCandidate}>
                <label>
                  Имя и фамилия
                  <input required value={candidateDraft.fullName} onChange={(e) => setCandidateDraft({ ...candidateDraft, fullName: e.target.value })} placeholder="Например, Иван Петров" />
                </label>

                <label>
                  Специализация
                  <input required value={candidateDraft.specialization} onChange={(e) => setCandidateDraft({ ...candidateDraft, specialization: e.target.value })} placeholder="Java Developer" />
                </label>

                <div className="form-row">
                  <label>
                    Опыт (лет)
                    <input type="number" min="0" required value={candidateDraft.experienceYears} onChange={(e) => setCandidateDraft({ ...candidateDraft, experienceYears: e.target.value })} />
                  </label>
                  <label>
                    Уровень
                    <select value={candidateDraft.level} onChange={(e) => setCandidateDraft({ ...candidateDraft, level: e.target.value })}>
                      <option>Junior</option>
                      <option>Middle</option>
                      <option>Senior</option>
                    </select>
                  </label>
                </div>

                <label>
                  Навыки через запятую
                  <input required value={candidateDraft.skills} onChange={(e) => setCandidateDraft({ ...candidateDraft, skills: e.target.value })} placeholder="Java, Spring, SQL" />
                </label>

                <div className="form-row">
                  <label>
                    Email
                    <input type="email" required value={candidateDraft.email} onChange={(e) => setCandidateDraft({ ...candidateDraft, email: e.target.value })} placeholder="name@example.com" />
                  </label>
                  <label>
                    Телефон
                    <input required value={candidateDraft.phone} onChange={(e) => setCandidateDraft({ ...candidateDraft, phone: e.target.value })} placeholder="+7 900 000-00-00" />
                  </label>
                </div>

                <label>
                  Описание
                  <textarea rows={3} value={candidateDraft.about} onChange={(e) => setCandidateDraft({ ...candidateDraft, about: e.target.value })} placeholder="Краткая информация о кандидате" />
                </label>

                <label>
                  Вакансия
                  <select value={candidateDraft.vacancyId} onChange={(e) => setCandidateDraft({ ...candidateDraft, vacancyId: e.target.value })}>
                    <option value="">Без назначения</option>
                    {vacancies.map((vacancy) => (
                      <option value={vacancy.id} key={vacancy.id}>{vacancy.title}</option>
                    ))}
                  </select>
                </label>

                <div className="modal-actions">
                  <button type="button" className="secondary-button" onClick={() => setModal(null)}>Отмена</button>
                  <button type="submit" className="primary-button">{editingCandidateId ? "Сохранить изменения" : "Сохранить кандидата"}</button>
                </div>
              </form>
            )}

            {modal === 'vacancy' && (
              <form className="entry-form" onSubmit={createVacancy}>
                <label>
                  Название вакансии
                  <input required value={vacancyDraft.title} onChange={(e) => setVacancyDraft({ ...vacancyDraft, title: e.target.value })} placeholder="Java Developer" />
                </label>

                <label>
                  Специализация
                  <input required value={vacancyDraft.specialization} onChange={(e) => setVacancyDraft({ ...vacancyDraft, specialization: e.target.value })} placeholder="Backend Development" />
                </label>

                <label>
                  Описание
                  <textarea rows={4} required value={vacancyDraft.description} onChange={(e) => setVacancyDraft({ ...vacancyDraft, description: e.target.value })} placeholder="Опишите задачи и требования" />
                </label>

                <label>
                  Требуемые навыки через запятую
                  <input required value={vacancyDraft.skills} onChange={(e) => setVacancyDraft({ ...vacancyDraft, skills: e.target.value })} placeholder="Java, Spring, SQL" />
                </label>

                <div className="form-row">
                  <label>
                    Минимальный опыт (лет)
                    <input type="number" min="0" required value={vacancyDraft.minExperienceYears} onChange={(e) => setVacancyDraft({ ...vacancyDraft, minExperienceYears: e.target.value })} />
                  </label>
                  <label>
                    Требуемый уровень
                    <select value={vacancyDraft.requiredLevel} onChange={(e) => setVacancyDraft({ ...vacancyDraft, requiredLevel: e.target.value })}>
                      <option>Junior</option>
                      <option>Middle</option>
                      <option>Senior</option>
                    </select>
                  </label>
                </div>

                <div className="modal-actions">
                  <button type="button" className="secondary-button" onClick={() => setModal(null)}>Отмена</button>
                  <button type="submit" className="primary-button">{editingVacancyId ? "Сохранить изменения" : "Сохранить вакансию"}</button>
                </div>
              </form>
            )}
          </div>
        </div>
      )}
    </div>
  )
}

export default App
