# Villager Optimizer - Requirements

## Overview
Mod server-side focado em otimizar 100% dos villagers (vanilla e mods) para reduzir lag sem quebrar mecânicas essenciais.

## Core Requirements

### 1. Otimizações de Pathfinding
**Objetivo**: Reduzir o custo computacional do pathfinding sem quebrar a movimentação

**Requisitos**:
- Reduzir frequência de recálculo de pathfinding
- Desabilitar pathfinding desnecessário (villagers parados)
- Otimizar busca por POIs (camas, workstations)
- Manter funcionalidade básica de movimento

**Critérios de Sucesso**:
- Villagers ainda se movem para camas/workstations
- Não ficam presos ou bugados
- Redução de 50-70% no custo de pathfinding

### 2. Otimizações de Brain/AI
**Objetivo**: Reduzir processamento de comportamentos sem afetar trades e trabalho

**Requisitos**:
- Reduzir tick rate de behaviors não-críticos
- Otimizar gossip system (fofoca entre villagers)
- Reduzir frequência de busca por POIs
- Manter sistema de trabalho funcional
- Manter sistema de trades funcional

**Critérios de Sucesso**:
- Trades funcionam normalmente
- Villagers trabalham e reestocam
- Redução de 40-60% no custo de AI

### 3. Otimizações de Inventário
**Objetivo**: Reduzir processamento de inventário e compartilhamento de itens

**Requisitos**:
- Reduzir frequência de compartilhamento de comida
- Otimizar verificação de inventário
- Reduzir processamento de breeding
- Manter mecânica de breeding funcional

**Critérios de Sucesso**:
- Breeding ainda funciona
- Villagers compartilham comida (mais devagar)
- Redução de 30-50% no custo de inventário

### 4. Compatibilidade Universal
**Objetivo**: Funcionar com todos os tipos de villagers

**Requisitos**:
- Detectar automaticamente villagers de mods
- Aplicar otimizações para qualquer classe que estende `Villager`
- Não quebrar mecânicas customizadas de mods
- Funcionar com villagers customizados

**Critérios de Sucesso**:
- Funciona com villagers vanilla
- Funciona com villagers de mods populares
- Não causa crashes ou bugs

### 5. Configurabilidade
**Objetivo**: Permitir ajuste fino das otimizações

**Requisitos**:
- Config para ativar/desativar cada otimização
- Config para ajustar intensidade das otimizações
- Config para excluir tipos específicos de villagers
- Valores padrão balanceados

**Critérios de Sucesso**:
- Arquivo de config claro e documentado
- Mudanças aplicadas sem restart (quando possível)
- Valores padrão funcionam bem na maioria dos casos

## Technical Requirements

### Performance
- Server-side only (não requer instalação no cliente)
- Overhead mínimo (<1% de CPU adicional)
- Compatível com servidores grandes (1000+ villagers)

### Compatibility
- Forge 1.20.1
- Compatível com outros mods de otimização
- Não conflita com mods de villagers customizados

### Maintainability
- Código limpo e documentado
- Logging para debugging
- Fácil de adicionar novas otimizações

## Non-Requirements (Fora do Escopo)

❌ GUI para configuração (apenas arquivo de config)
❌ Otimização de outras entidades (apenas villagers)
❌ Mudanças visuais ou de comportamento perceptíveis
❌ Networking customizado (server-side only)

## Success Metrics

### Performance
- **Redução de lag**: 50-70% menos TPS usado por villagers
- **Escalabilidade**: Suportar 2x mais villagers com mesmo TPS
- **Overhead**: <1% de CPU adicional do mod

### Functionality
- **Trades**: 100% funcional
- **Breeding**: 100% funcional
- **Trabalho**: 100% funcional (restock, etc.)
- **Movimento**: 90%+ funcional (pode ser mais lento)

### Compatibility
- **Mods testados**: Funciona com top 10 mods de villagers
- **Crashes**: Zero crashes relacionados ao mod
- **Conflitos**: Zero conflitos com mods de otimização

## Priority

### Must Have (P0)
1. Otimização de pathfinding
2. Otimização de brain/AI
3. Compatibilidade universal (vanilla + mods)
4. Config básico

### Should Have (P1)
5. Otimização de inventário
6. Config avançado
7. Logging detalhado

### Nice to Have (P2)
8. Métricas de performance em tempo real
9. Comandos para debug
10. Whitelist/blacklist de villagers específicos

## Risks & Mitigations

### Risk 1: Quebrar mecânicas essenciais
**Mitigation**: Testes extensivos, configs para desabilitar otimizações problemáticas

### Risk 2: Incompatibilidade com mods
**Mitigation**: Usar reflexão e detecção automática, testar com mods populares

### Risk 3: Performance pior em alguns casos
**Mitigation**: Configs para ajustar intensidade, valores padrão conservadores

## Timeline Estimate

- **Setup & Structure**: 30 min
- **Pathfinding Optimization**: 1-2 hours
- **Brain/AI Optimization**: 1-2 hours
- **Inventory Optimization**: 1 hour
- **Config System**: 30 min
- **Testing & Refinement**: 1-2 hours

**Total**: 4-7 hours

## Notes

- Foco em **reduzir frequência** ao invés de desabilitar completamente
- Manter **mecânicas visíveis** funcionando (trades, trabalho, breeding)
- Otimizar **comportamentos invisíveis** (gossip, pathfinding, busca de POIs)
- Priorizar **compatibilidade** sobre otimização máxima
