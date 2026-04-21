import { Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import Books from './pages/Books';
import Login from './pages/Login';
import { AuthProvider } from './context/AuthContext';

function App() {
    return (
        <AuthProvider>
            <Navbar />
            <Routes>
                <Route path="/" element={<h2 className="m-4">Home Page 🏠</h2>} />
                <Route path="/books" element={<Books />} />
                <Route path="/login" element={<Login />} />
            </Routes>
        </AuthProvider>
    );
}

export default App;