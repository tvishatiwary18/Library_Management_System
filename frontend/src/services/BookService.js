import API from './api';

export const getBooks = async () => {
    const response = await API.get('/books');
    return response.data;
};