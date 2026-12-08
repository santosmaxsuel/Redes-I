<div align="center">

# 🌐 Redes de Computadores I

**Simulação de protocolos e mecanismos de comunicação em redes de computadores**

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Linux](https://img.shields.io/badge/Linux-FCC624?style=for-the-badge&logo=linux&logoColor=black)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

[Sobre](#-sobre) • [Projetos](#-projetos) • [Execução](#-execução) • [Referências](#-referências)

</div>

## 📖 Sobre

Repositório destinado aos trabalhos práticos da disciplina **Redes de Computadores I (DCET 0741)**, do curso de Ciência da Computação da Universidade Estadual do Sudoeste da Bahia (UESB).

Os projetos abrangem as subcamadas LLC (Logical Link Control) e MAC (Medium Access Control) da camada de Enlace de Dados.

Os projetos têm como objetivo simular a comunicação entre dispositivos por meio da implementação progressiva de mecanismos das camadas Física e de Enlace de Dados, permitindo visualizar o processamento e a transmissão das informações em interfaces gráficas.

| Informação | Descrição |
| :--- | :--- |
| Instituição | Universidade Estadual do Sudoeste da Bahia - UESB |
| Disciplina | Redes de Computadores I |
| Professor | Marlos Marques |
| Linguagem | Java |

## 📂 Projetos

| Etapa | Projeto | Diretório |
| :---: | :--- | :---: |
| Extra | Manipulação de Bits | [Acessar](./Manipulacao_De_Bits/) |
| 01 | Camada Física | [Acessar](./Camada_Fisica/) |
| 02 | Camada de Enlace - Enquadramento | [Acessar](./Camada_De_Enlace_LLC_Enquadramento/) |
| 03 | Camada de Enlace - Controle de Erros | [Acessar](./Camada_De_Enlace_LLC_Controle_De_Erros/) |
| 04 | Camada de Enlace - Controle de Fluxo | [Acessar](./Camada_De_Enlace_LLC_Controle_De_Fluxo/) |
| 05 | Camada de Enlace - MAC: Protocolos de Acesso ao Meio | [Acessar](./Camada_De_Enlace_MAC_Acesso_Ao_Meio/) |

---


---

### 📡 Trabalho 01 - Camada Física

Simulação da transmissão de informações na camada física, explorando os algoritmos de codificação estudados em aula e a representação dos dados no meio de comunicação.

**Principais conceitos**

- Codificação e decodificação dos dados.
- Visualização gráfica da transmissão dos sinais.

**Interface gráfica**

<div align="center">
<table>
  <tr>
    <th width="50%">Tela inicial</th>
    <th width="50%">Simulação</th>
  </tr>
  <tr>
    <td align="center"><img src="./Camada_Fisica/docs/TelaInicial.png" alt="Captura da tela inicial" width="100%"></td>
    <td align="center"><img src="./Camada_Fisica/docs/Simulacao.png" alt="Captura da simulação" width="100%"></td>
  </tr>
</table>
</div>

[📁 Código-fonte](./Camada_Fisica/)

---

### 📦 Trabalho 02 - Camada de Enlace: Enquadramento

Implementação dos mecanismos de enquadramento da subcamada LLC, delimitando os dados transmitidos e simulando problemas no meio de comunicação.

**Principais conceitos**

- Formação e delimitação de quadros.
- Simulação de alteração de um bit por quadro, quando ocorre um problema.
- Probabilidade de ocorrência configurável de 0% a 100%, em intervalos de 10%.
- Indicação do resultado da transmissão no receptor.

**Interface gráfica**

<div align="center">
<table>
  <tr>
    <th width="50%">Tela inicial</th>
    <th width="50%">Simulação</th>
  </tr>
  <tr>
    <td align="center"><img src="./Camada_De_Enlace_LLC_Enquadramento/docs/TelaInicial.png" alt="Captura da tela inicial" width="100%"></td>
    <td align="center"><img src="./Camada_De_Enlace_LLC_Enquadramento/docs/Simulacao.png" alt="Captura da simulação" width="100%"></td>
  </tr>
</table>
</div>

[📁 Código-fonte](./Camada_De_Enlace_LLC_Enquadramento/)

---

### 🛡️ Trabalho 03 - Camada de Enlace: Controle de Erros

Implementação de mecanismos para verificar a integridade dos quadros recebidos, substituindo a sinalização artificial de erros por algoritmos de detecção.

**Principais conceitos**

- Aplicação dos algoritmos de controle de erros estudados.
- Reconhecimento positivo (ACK).
- Temporização e retransmissão de quadros.

**Interface gráfica**

<div align="center">
<table>
  <tr>
    <th width="50%">Tela inicial</th>
    <th width="50%">Simulação</th>
  </tr>
  <tr>
    <td align="center"><img src="./Camada_De_Enlace_LLC_Controle_De_Erros/docs/TelaInicial.png" alt="Captura da tela inicial" width="100%"></td>
    <td align="center"><img src="./Camada_De_Enlace_LLC_Controle_De_Erros/docs/Simulacao.png" alt="Captura da simulação" width="100%"></td>
  </tr>
</table>
</div>

[📁 Código-fonte](./Camada_De_Enlace_LLC_Controle_De_Erros/)

---

### 🔄 Trabalho 04 - Camada de Enlace: Controle de Fluxo

Simulação de protocolos de janelas deslizantes para coordenar o envio e o recebimento de quadros entre transmissor e receptor.

**Principais conceitos**

- Janela deslizante de 1 bit.
- Janela deslizante Go-Back-N (retransmissão integral).
- Janela deslizante com retransmissão seletiva (Selective Repeat).

**Interface gráfica**

<div align="center">
<table>
  <tr>
    <th width="50%">Tela inicial</th>
    <th width="50%">Simulação</th>
  </tr>
  <tr>
    <td align="center"><img src="./Camada_De_Enlace_LLC_Controle_De_Fluxo/docs/TelaInicial.png" alt="Captura da tela inicial" width="100%"></td>
    <td align="center"><img src="./Camada_De_Enlace_LLC_Controle_De_Fluxo/docs/Simulacao.png" alt="Captura da simulação" width="100%"></td>
  </tr>
</table>
</div>

[📁 Código-fonte](./Camada_De_Enlace_LLC_Controle_De_Fluxo/)

---

### 📶 Trabalho 05 - Camada de Enlace: MAC - Protocolos de Acesso ao Meio

Simulação dos protocolos de acesso ao meio compartilhado da subcamada MAC (Medium Access Control), explorando a disputa pelo canal entre estações concorrentes, a ocorrência de colisões e as estratégias de retransmissão.

**Protocolos implementados**

- **ALOHA puro (Pure ALOHA):** transmissão sem escuta prévia do canal.
- **ALOHA segmentado (Slotted ALOHA):** transmissão no início de intervalos de tempo (slots).
- **CSMA não persistente:** espera aleatória antes de verificar novamente um canal ocupado.
- **CSMA 1-persistente:** escuta contínua e transmissão quando o canal fica livre.
- **CSMA p-persistente:** transmissão com probabilidade p em slots livres.
- **CSMA/CD:** detecção de colisões, sinal JAM e espera exponencial (backoff).

**Interface gráfica**

<div align="center">
<table>
  <tr>
    <th width="50%">Tela inicial</th>
    <th width="50%">Simulação</th>
  </tr>
  <tr>
    <td align="center"><img src="./Camada_De_Enlace_MAC_Acesso_Ao_Meio/docs/TelaInicial.png" alt="Captura da tela inicial" width="100%"></td>
    <td align="center"><img src="./Camada_De_Enlace_MAC_Acesso_Ao_Meio/docs/Simulacao.png" alt="Captura da simulação" width="100%"></td>
  </tr>
</table>
</div>

[📁 Código-fonte](./Camada_De_Enlace_MAC_Acesso_Ao_Meio/)

---

## 🚀 Execução

Os trabalhos utilizam Java e possuem como ponto de entrada o arquivo `Principal.java`, conforme as orientações da disciplina.

Clone o repositório, entre no diretório do trabalho desejado e compile o programa:

```bash
javac Principal.java
java Principal
```

## 📚 Referências

- TANENBAUM, Andrew S.; WETHERALL, David J. *Redes de Computadores*. 5ª edição.

## 📄 Licença

Este repositório está sob a licença [MIT](./LICENSE).

---

<div align="center">

Desenvolvido por **[Maxsuel Santos](https://github.com/santosmaxsuel)**  
Ciência da Computação - UESB

</div>