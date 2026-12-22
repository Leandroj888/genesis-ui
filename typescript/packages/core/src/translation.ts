import type { TranslationLabel } from './metadata-client.js';
import { ownValue } from './own-value.js';
export type TranslationProvider = (key: string, locale: string) => string | undefined;
export type Translator = (label: TranslationLabel) => string;
export type Dictionaries = Readonly<Record<string, Readonly<Record<string, string>>>>;
export function createTranslator(locale: string, dictionaries: Dictionaries, provider?: TranslationProvider): Translator {
  return label => {
    const custom = provider?.(label.key, locale);
    if (custom !== undefined && custom.trim() !== '') return custom;
    const dictionary = ownValue(dictionaries, locale);
    const translated = dictionary === undefined ? undefined : ownValue(dictionary, label.key);
    return translated !== undefined && translated.trim() !== '' ? translated : label.defaultValue;
  };
}
