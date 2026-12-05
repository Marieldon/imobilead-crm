package imobilead.service;

import imobilead.dao.AnexoDAO;
import imobilead.dao.ArquivoDAO;
import imobilead.exception.RegraNegocioException;
import imobilead.model.Anexo;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AnexoService {

    private static final long TAMANHO_MAXIMO_BYTES = 5L * 1024 * 1024;
    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of("pdf", "jpg", "jpeg", "png");

    private final AnexoDAO anexoDAO = new AnexoDAO();
    private final ArquivoDAO arquivoDAO = new ArquivoDAO();

    public List<Anexo> listarDoCliente(int idCliente) throws SQLException, RegraNegocioException {
        return anexoDAO.listarPorCliente(idCliente);
    }

    public List<Anexo> listarDaOportunidade(int idOportunidade) throws SQLException, RegraNegocioException {
        return anexoDAO.listarPorOportunidade(idOportunidade);
    }

    public void anexarAoCliente(int idCliente, File arquivo) throws SQLException, RegraNegocioException {
        anexar(arquivo, idCliente, null, "cliente #" + idCliente);
    }

    public void anexarAOportunidade(int idOportunidade, File arquivo) throws SQLException, RegraNegocioException {
        anexar(arquivo, null, idOportunidade, "oportunidade #" + idOportunidade);
    }

    public void baixar(int idAnexo, File destino) throws SQLException, RegraNegocioException {
        Anexo anexo = anexoDAO.buscarPorId(idAnexo);
        if (anexo == null) {
            throw new RegraNegocioException("Anexo não encontrado.");
        }
        if (destino == null) {
            throw new RegraNegocioException("Destino de download inválido.");
        }

        try {
            arquivoDAO.copiar(anexo.getCaminhoArquivo(), destino);
            RegistroLog.registrar("Download do anexo #" + idAnexo + " (" + anexo.getNomeOriginal() + ")");
        } catch (IOException e) {
            throw new RegraNegocioException("Erro ao baixar arquivo: " + e.getMessage());
        }
    }

    public void remover(int idAnexo) throws SQLException, RegraNegocioException {
        Anexo anexo = anexoDAO.buscarPorId(idAnexo);
        if (anexo == null) {
            throw new RegraNegocioException("Anexo não encontrado.");
        }

        String caminho = anexo.getCaminhoArquivo();
        anexoDAO.remover(idAnexo);

        try {
            arquivoDAO.apagar(caminho);
        } catch (IOException e) {
            RegistroLog.registrar("Aviso: falha ao apagar arquivo '" + caminho + "' após remover anexo #" + idAnexo);
        }

        RegistroLog.registrar("Remoção do anexo #" + idAnexo + " (" + anexo.getNomeOriginal() + ")");
    }

    private void anexar(File arquivo, Integer idCliente, Integer idOportunidade, String origemLog)
            throws SQLException, RegraNegocioException {
        validarArquivo(arquivo);

        String extensao = extrairExtensao(arquivo.getName()).toUpperCase(Locale.ROOT);
        String tipo = "JPG".equals(extensao) || "JPEG".equals(extensao) ? "JPG" : extensao;

        try {
            String caminhoSalvo = arquivoDAO.salvar(arquivo, "anexos");
            Anexo anexo = new Anexo(
                    0,
                    arquivo.getName(),
                    caminhoSalvo,
                    tipo,
                    arquivo.length(),
                    LocalDateTime.now(),
                    idCliente,
                    idOportunidade
            );
            anexoDAO.inserir(anexo);
            RegistroLog.registrar("Upload do anexo '" + arquivo.getName() + "' em " + origemLog);
        } catch (IOException e) {
            throw new RegraNegocioException("Erro ao salvar arquivo no disco: " + e.getMessage());
        }
    }

    private void validarArquivo(File arquivo) throws RegraNegocioException {
        if (arquivo == null || !arquivo.exists() || !arquivo.isFile()) {
            throw new RegraNegocioException("Selecione um arquivo válido.");
        }
        if (arquivo.length() > TAMANHO_MAXIMO_BYTES) {
            throw new RegraNegocioException("Arquivo excede o tamanho máximo de 5 MB.");
        }
        String ext = extrairExtensao(arquivo.getName()).toLowerCase(Locale.ROOT);
        if (!EXTENSOES_PERMITIDAS.contains(ext)) {
            throw new RegraNegocioException("Formato inválido. Use apenas PDF, JPG, JPEG ou PNG.");
        }
    }

    private String extrairExtensao(String nomeArquivo) {
        if (nomeArquivo == null) {
            return "";
        }
        int idx = nomeArquivo.lastIndexOf('.');
        if (idx < 0 || idx == nomeArquivo.length() - 1) {
            return "";
        }
        return nomeArquivo.substring(idx + 1);
    }
}