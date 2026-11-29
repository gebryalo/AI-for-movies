const moodTextArea = document.getElementById('mood-textarea');
const searchButton = document.getElementById('search-button');
const API_BASE_URL = window.location.origin.startsWith('http')
    ? window.location.origin
    : 'http://localhost:8080';

document.addEventListener('DOMContentLoaded', () => {
    setupEventListeners();
});

function setupEventListeners() {
    if (!moodTextArea || !searchButton) return;

    moodTextArea.addEventListener('keypress', (event) => {
        if (event.key === 'Enter' && !event.shiftKey) {
            event.preventDefault();
            handleSearch();
        }
    });

    searchButton.addEventListener('click', handleSearch);
}

async function handleSearch() {
    const mood = moodTextArea.value.trim();

    if (!mood) {
        alert('Por favor, descreva como você está se sentindo.');
        return;
    }

    searchButton.disabled = true;

    try {
        const response = await fetch(`${API_BASE_URL}/api/recomendacoes`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userPrompt: mood })
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data?.erro || `Erro HTTP: ${response.status}`);
        }

        const filmes = Array.isArray(data)
            ? data
            : (Array.isArray(data?.results) ? data.results : []);

        if (filmes.length === 0) {
            alert('Nenhum filme encontrado para esse pedido.');
            return;
        }

        const resultsDiv = document.getElementById('results');
        const moviesGrid = document.getElementById('movies-grid');
        resultsDiv.classList.add('show');

        moviesGrid.innerHTML = filmes.map((movie) => {
            const poster = movie.posterPath ?? movie.poster_path;
            const rating = movie.voteAverage ?? movie.vote_average;
            const posterUrl = poster ? `https://image.tmdb.org/t/p/w500${poster}` : '';

            return `<div class="movie-card">
                <div class="movie-poster">
                    ${posterUrl ? `<img src="${posterUrl}" alt="${movie.title}" />` : '<div class="no-poster">Sem cartaz</div>'}
                </div>
                <div class="movie-info">
                    <div class="movie-title">${movie.title}</div>
                    <div class="movie-overview">${movie.overview || 'Sem descrição.'}</div>
                    <div class="movie-rating">⭐ ${rating != null ? Number(rating).toFixed(1) : 'N/A'} / 10</div>
                </div>
            </div>`;
        }).join('');
    } catch (error) {
        console.error('Erro ao buscar recomendação:', error);
        alert(error.message || 'Não foi possível buscar recomendações.');
    } finally {
        searchButton.disabled = false;
    }
}
