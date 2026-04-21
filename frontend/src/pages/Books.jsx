import { useEffect, useState } from 'react';
import api from '../services/api';

export default function Books() {
    const [books, setBooks] = useState([]);

    useEffect(() => {
        api.get('/books')
            .then(res => {
                console.log(res.data); // DEBUG
                setBooks(res.data);
            })
            .catch(err => {
                console.error("Error fetching books:", err);
            });
    }, []);

    return (
        <div className="container mt-4">
            <h2>Books 📚</h2>

            <div className="row">
                {books && books.map(book => (
                    <div className="col-md-4 mb-4" key={book.id}>
                        <div className="card p-3">

                            <h5>{book.title}</h5>
                            <p><b>Author:</b> {book.author}</p>

                            {/* SIMPLE BUTTON */}
                            <button className="btn btn-success">
                                Borrow
                            </button>

                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
}