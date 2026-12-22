import type { Dictionaries } from '@genesis-local/core';
export const dictionaries: Dictionaries = {
  'pt-BR': {
    'customer.title':'Dados do cliente','customer.creditLimit.label':'Limite de crédito','customer.name.label':'Nome','customer.status.label':'Situação',
    'enum.customer.status.ACTIVE':'Ativo','enum.customer.status.INACTIVE':'Inativo',
    'ui.required':'Obrigatório','ui.optional':'Opcional','ui.choose':'Selecione uma opção','ui.validate':'Validar formulário','validation.notEmpty':'Informe um nome.',
    'ui.valid':'Formulário válido. Nenhum dado foi enviado.',
    'demo.title':'Cadastro de clientes','demo.subtitle':'Preencha e compare duas instâncias independentes do mesmo formulário.',
    'demo.native':'HTML nativo','demo.lab':'Laboratório visual',
    'demo.adapter':'Aparência','demo.locale':'Idioma','demo.readOnly':'Somente leitura','demo.disabled':'Desabilitar campos',
    'demo.primary':'Cadastro principal','demo.secondary':'Cadastro independente','demo.retry':'Recarregar formulários',
    'demo.loading':'Carregando formulários…','demo.connected':'Conectado ao servidor','demo.custom':'Componente de moeda personalizado',
    'demo.footer':'Demonstração local: a validação não salva nem envia dados.',
    'error.network':'Não foi possível obter o formulário. Verifique a conexão e tente novamente.',
    'error.incompatible-version':'A versão deste formulário é incompatível com esta aplicação.',
    'error.invalid-contract':'O servidor retornou um formulário inválido.',
    'error.not-authorized':'Você não tem acesso a este formulário.',
    'error.not-found':'Este formulário não está disponível.',
    'error.http-error':'O serviço de formulários está temporariamente indisponível.',
    'error.aborted':'O carregamento foi cancelado.','error.invalid-request':'Não foi possível solicitar este formulário.'
  },
  en: {
    'customer.title':'Customer details','customer.creditLimit.label':'Credit limit','customer.name.label':'Name','customer.status.label':'Status',
    'enum.customer.status.ACTIVE':'Active','enum.customer.status.INACTIVE':'Inactive',
    'ui.required':'Required','ui.optional':'Optional','ui.choose':'Choose an option','ui.validate':'Validate form','validation.notEmpty':'Enter a name.',
    'ui.valid':'Valid form. No data was sent.',
    'demo.title':'Customer registration','demo.subtitle':'Complete and compare two independent instances of the same form.',
    'demo.native':'Native HTML','demo.lab':'Visual lab',
    'demo.adapter':'Appearance','demo.locale':'Language','demo.readOnly':'Read only','demo.disabled':'Disable fields',
    'demo.primary':'Primary registration','demo.secondary':'Independent registration','demo.retry':'Reload forms',
    'demo.loading':'Loading forms…','demo.connected':'Connected to the server','demo.custom':'Custom currency component',
    'demo.footer':'Local demonstration: validation does not save or send data.',
    'error.network':'Unable to load the form. Check your connection and try again.',
    'error.incompatible-version':'This form version is incompatible with this application.',
    'error.invalid-contract':'The server returned an invalid form.',
    'error.not-authorized':'You do not have access to this form.','error.not-found':'This form is unavailable.',
    'error.http-error':'The form service is temporarily unavailable.','error.aborted':'Loading was cancelled.','error.invalid-request':'Unable to request this form.'
  }
};
