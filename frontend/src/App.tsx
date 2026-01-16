import { BrowserRouter, Route } from 'react-router-dom'
import './App.css'
import { Navbar } from './components/Navbar'
import { UserProvider } from './features/users/context/UserProvider'
import { UserService } from './features/users/services/UserService'
import UserList from './features/users/UserList'
import { Routes } from 'react-router-dom'

function UserPage() {
  return (
    <UserProvider userService={userService}>
      <h2>Users</h2>
      <UserList />
    </UserProvider>
  )
}

function MeetingsPage() {
  return (
    <div>
      <h1>Meetings Page</h1>
      <p>This is where meetings would be managed.</p>
    </div>
  )
}

// Dependency Injection: Create service instance with full backend URL
const userService = new UserService('http://localhost:8080/api/users');

function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/meetings" element={<MeetingsPage />} />
        <Route path="/users" element={<UserPage />} />
      </Routes>
    </BrowserRouter>
    
  )
}

export default App
