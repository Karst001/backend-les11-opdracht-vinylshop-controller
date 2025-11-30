package nl.novi.vinylshop.services;

import nl.novi.vinylshop.entities.GenreEntity;
import nl.novi.vinylshop.repositories.GenreRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenreService {
    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    public List<GenreEntity> findAllGenres() {
        return genreRepository.findAll();
    }

    public GenreEntity findGenreById(Long id) {
        GenreEntity result = getGenreById(id);

        if (result != null) {
            return genreRepository.findById(id).orElse(null);
        }
        return null;
    }

    public GenreEntity createGenre(GenreEntity genre) {
        return genreRepository.save(genre);
    }

    public GenreEntity updateGenre(Long id, GenreEntity genre) {
        GenreEntity result = (getGenreById(id));
        if (result != null) {
            // Update fields only, not the id
            result.setName(genre.getName());
            result.setDescription(genre.getDescription());

            //save to database
            return genreRepository.save(result);
        }
        return null;
    }


    public GenreEntity updateGenreDbFunction(Long id, GenreEntity genre) {
        //This method uses a stored function inside the database, it avoids two round trips to the database, just one call is enough, the database function handles the rest
        //Think big... bol.com, Amazon etc will have 100's of thousands of transactions daily, so is it efficient to have 200,000 calls to the database while it can be done with only 100,000?

        // Call the database function
        Long updatedId = genreRepository.updateGenreDbFunction( id, genre.getName(), genre.getDescription());

        // Function returns 0 when no row was updated
        if (updatedId == null || updatedId == 0L) {
            return null;   // record was not found
        }

        return genre;  //record was found
    }

    public void deleteGenre(Long id) {
        genreRepository.deleteById(id);
    }


    //private function to check if record exists
    private GenreEntity getGenreById(Long id) {
        // First check if record exists in database
        GenreEntity existing = genreRepository.findById(id).orElse(null);

        if (existing == null) {
            // record not found
            return null;
        }
        return existing;    //return the found Entity
    }
}
